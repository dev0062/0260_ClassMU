package com.example.projectpam.model.repository

import com.example.projectpam.model.local.room.ClassMuDao
import com.example.projectpam.model.local.room.DetailBroadcastEntity
import com.example.projectpam.model.local.room.KrsEntity
import com.example.projectpam.model.mapper.toDomain
import com.example.projectpam.model.mapper.toEntity
import com.example.projectpam.api.dto.BroadcastDto
import com.example.projectpam.api.dto.BroadcastPayloadRequest
import com.example.projectpam.api.dto.CoursePayloadRequest
import com.example.projectpam.api.dto.CreateKrsRequest
import com.example.projectpam.api.dto.CreateUserRequest
import com.example.projectpam.api.dto.LoginRequest
import com.example.projectpam.api.dto.ReactionRequest
import com.example.projectpam.api.dto.ResetPasswordRequest
import com.example.projectpam.api.dto.ToggleUserStatusRequest
import com.example.projectpam.api.service.ServiceApiClassMu
import com.example.projectpam.api.dto.UpdateUserRequest
import com.example.projectpam.model.domain.AuthResult
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.util.UUID

/**
 * Implementasi Offline-First Repository (Lapisan Data -> implementasi kontrak Domain):
 * - Room Database (SQLite) menyimpan cache lokal untuk dukungan mode offline (REQ-MHS-5).
 * - Retrofit API menyinkronkan seluruh modul Auth, Admin, Dosen, dan Mahasiswa ke PostgreSQL.
 */
class OfflineFirstClassMuRepository(
    private val dao: ClassMuDao,
    private val apiService: ServiceApiClassMu,
    private val uploadImageHandler: (suspend (uriString: String, bearerToken: String) -> String?)? = null,
    private val fcmSyncHandler: (suspend (user: UserModel, courses: List<CourseInfo>, bearerToken: String) -> Unit)? = null
) : ClassMuRepository {

    override fun observeUsers(): Flow<List<UserModel>> =
        dao.observeAllUsers().map { list -> list.map { it.toDomain() } }

    override fun observeCourses(): Flow<List<CourseInfo>> =
        dao.observeAllCourses().map { list -> list.map { it.toDomain() } }

    override fun observeKrs(): Flow<List<KrsEntry>> =
        dao.observeAllKrs().map { list -> list.map { it.toDomain() } }

    override fun observeBroadcasts(): Flow<List<BroadcastMessage>> =
        combine(
            dao.observeAllBroadcasts(),
            dao.observeAllReadReceipts()
        ) { broadcasts, receipts ->
            val readMap = receipts
                .filter { it.isRead }
                .groupBy { it.idPengumuman }
                .mapValues { (_, items) -> items.map { it.idMahasiswa }.toSet() }

            val reactionMap = receipts
                .filter { !it.reaction.isNullOrBlank() }
                .groupBy { it.idPengumuman }
                .mapValues { (_, items) ->
                    items.associate { it.idMahasiswa to it.reaction!! }
                }

            broadcasts.map { entity ->
                entity.toDomain(
                    readByUserIds = readMap[entity.idPengumuman].orEmpty(),
                    reactionsByUserId = reactionMap[entity.idPengumuman].orEmpty()
                )
            }
        }

    override suspend fun getUserById(userId: String): UserModel? =
        dao.getUserById(userId)?.toDomain()

    override suspend fun authenticate(identifier: String, password: String): AuthResult {
        val cleanId = identifier.trim()
        val cleanPass = password.trim()
        if (cleanId.isEmpty() || cleanPass.isEmpty()) {
            return AuthResult.EmptyFields
        }

        // Autentikasi utama by Email UMY ke Backend REST API PostgreSQL (View v_ringkasan_user);
        // bila server tidak terjangkau (offline), fallback ke cache lokal Room (SRS 5.4).
        val remoteAttempt = runCatching {
            apiService.login(LoginRequest(email = cleanId, password = cleanPass))
        }
        val remoteSuccess = remoteAttempt.getOrNull()
        if (remoteSuccess != null) {
            if (!remoteSuccess.user.isActive) {
                return AuthResult.AccountInactive
            }
            val domainUser = remoteSuccess.user.toDomain(localPassword = cleanPass)
            dao.insertUser(remoteSuccess.user.toEntity(localPassword = cleanPass))
            syncAfterLogin(domainUser, remoteSuccess.token)
            return AuthResult.Success(
                user = domainUser,
                token = remoteSuccess.token
            )
        }
        val remoteError = remoteAttempt.exceptionOrNull()
        if (remoteError is HttpException) {
            return when (remoteError.code()) {
                403 -> AuthResult.AccountInactive
                401 -> AuthResult.InvalidCredentials
                else -> AuthResult.InvalidCredentials
            }
        }

        if (dao.countUsers() == 0) {
            return AuthResult.ServerUnreachable
        }

        val entity = dao.findUserByIdentifier(cleanId) ?: return AuthResult.InvalidCredentials
        if (entity.passwordHash != cleanPass) {
            return AuthResult.InvalidCredentials
        }
        if (!entity.isActive) {
            return AuthResult.AccountInactive
        }

        return AuthResult.Success(user = entity.toDomain(), token = "")
    }

    private suspend fun syncAfterLogin(user: UserModel, bearerToken: String) {
        if (bearerToken.isBlank()) return
        val authHeader = "Bearer $bearerToken"
        runCatching {
            when (user.role) {
                UserRole.ADMIN -> {
                    val remoteUsers = apiService.getUsers(authHeader)
                    if (remoteUsers.isNotEmpty()) {
                        dao.insertUsers(remoteUsers.map { it.toEntity() })
                        dao.deleteUsersNotIn(remoteUsers.map { it.idUser })
                    }
                    runCatching {
                        val remoteCourses = apiService.getCourses(authHeader)
                        dao.deleteAllCourses()
                        if (remoteCourses.isNotEmpty()) {
                            dao.insertCourses(remoteCourses.map { it.toEntity() })
                        }
                    }
                    runCatching {
                        val remoteKrs = apiService.getKrs(authHeader)
                        dao.deleteAllKrs()
                        if (remoteKrs.isNotEmpty()) {
                            dao.insertKrsEntries(remoteKrs.map { it.toEntity() })
                        }
                    }
                }
                UserRole.DOSEN, UserRole.MAHASISWA -> {
                    val remoteCourses = apiService.getCourses(authHeader)
                    val mappedCourseEntities = remoteCourses.map { it.toEntity() }
                    if (mappedCourseEntities.isNotEmpty()) {
                        dao.insertCourses(mappedCourseEntities)
                    }
                    if (user.role == UserRole.MAHASISWA) {
                        dao.deleteKrsByMahasiswa(user.id)
                        if (remoteCourses.isNotEmpty()) {
                            val krsEntries = remoteCourses.map { course ->
                                KrsEntity(
                                    idKrs = "krs_${user.id}_${course.idMk}_${course.kelas}",
                                    idMahasiswa = user.id,
                                    idMk = course.idMk,
                                    semester = course.semester,
                                    kelas = course.kelas,
                                    namaMahasiswa = user.nama,
                                    namaMk = course.namaMk
                                )
                            }
                            dao.insertKrsEntries(krsEntries)
                        }
                    }

                    fcmSyncHandler?.invoke(
                        user,
                        mappedCourseEntities.map { it.toDomain() },
                        bearerToken
                    )

                    val remoteBroadcasts = apiService.getBroadcasts(authHeader)
                    syncRemoteBroadcastDetails(remoteBroadcasts, currentUserId = user.id)
                }
            }
        }
    }

    override suspend fun syncFromServerIfAvailable(
        bearerToken: String?,
        currentUser: UserModel?
    ): Boolean {
        if (bearerToken.isNullOrBlank()) return false
        if (currentUser != null) {
            return runCatching {
                syncAfterLogin(currentUser, bearerToken)
                true
            }.getOrDefault(false)
        }

        val authHeader = "Bearer $bearerToken"
        return runCatching {
            runCatching {
                val remoteUsers = apiService.getUsers(authHeader)
                if (remoteUsers.isNotEmpty()) {
                    dao.insertUsers(remoteUsers.map { it.toEntity() })
                    dao.deleteUsersNotIn(remoteUsers.map { it.idUser })
                }
            }
            val remoteCourses = apiService.getCourses(authHeader)
            if (remoteCourses.isNotEmpty()) {
                dao.insertCourses(remoteCourses.map { it.toEntity() })
            }
            val remoteBroadcasts = apiService.getBroadcasts(authHeader)
            syncRemoteBroadcastDetails(remoteBroadcasts, currentUserId = null)
            true
        }.getOrDefault(false)
    }

    override suspend fun addUser(
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String?
    ): UserSaveResult {
        if (dao.countByNomorInduk(nomorInduk.trim()) > 0) {
            return UserSaveResult.DuplicateIdentifier
        }
        if (dao.countByEmail(email.trim()) > 0) {
            return UserSaveResult.DuplicateEmail
        }

        if (!bearerToken.isNullOrBlank()) {
            val remoteAttempt = runCatching {
                apiService.createUser(
                    bearerToken = "Bearer $bearerToken",
                    request = CreateUserRequest(
                        nomorInduk = nomorInduk.trim(),
                        namaLengkap = nama.trim(),
                        email = email.trim(),
                        password = password,
                        role = role.name,
                        prodi = prodi.trim(),
                        isActive = isActive
                    )
                )
            }
            val remoteCreated = remoteAttempt.getOrNull()
            if (remoteCreated != null) {
                dao.insertUser(remoteCreated.toEntity(localPassword = password))
                return UserSaveResult.Success(remoteCreated.toDomain(localPassword = password))
            }
            val err = remoteAttempt.exceptionOrNull()
            if (err is HttpException && err.code() == 409) {
                return UserSaveResult.DuplicateIdentifier
            }
        }

        val now = ClassMuUtils.currentWibTimestamp()
        val newUser = UserModel(
            id = "u-${UUID.randomUUID().toString().take(6)}",
            nomorInduk = nomorInduk.trim(),
            nama = nama.trim(),
            email = email.trim(),
            password = password,
            role = role,
            prodi = prodi.trim(),
            isActive = isActive,
            createdAt = now,
            updatedAt = now
        )
        dao.insertUser(newUser.toEntity())
        return UserSaveResult.Success(newUser)
    }

    override suspend fun updateUser(
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String?
    ): UserSaveResult {
        if (dao.countByNomorInduk(nomorInduk.trim(), excludeId = userId) > 0) {
            return UserSaveResult.DuplicateIdentifier
        }
        if (dao.countByEmail(email.trim(), excludeId = userId) > 0) {
            return UserSaveResult.DuplicateEmail
        }

        if (!bearerToken.isNullOrBlank()) {
            val remoteAttempt = runCatching {
                apiService.updateUser(
                    bearerToken = "Bearer $bearerToken",
                    userId = userId,
                    request = UpdateUserRequest(
                        nomorInduk = nomorInduk.trim(),
                        namaLengkap = nama.trim(),
                        email = email.trim(),
                        role = role.name,
                        prodi = prodi.trim(),
                        isActive = isActive
                    )
                )
            }
            val remoteUpdated = remoteAttempt.getOrNull()
            if (remoteUpdated != null) {
                val existingPass = dao.getUserById(userId)?.passwordHash.orEmpty()
                dao.insertUser(remoteUpdated.toEntity(localPassword = existingPass))
                return UserSaveResult.Success(remoteUpdated.toDomain(localPassword = existingPass))
            }
            val err = remoteAttempt.exceptionOrNull()
            if (err is HttpException && err.code() == 409) {
                return UserSaveResult.DuplicateIdentifier
            }
        }

        val existing = dao.getUserById(userId) ?: return UserSaveResult.InvalidInput
        val updated = existing.copy(
            namaLengkap = nama.trim(),
            nomorInduk = nomorInduk.trim(),
            email = email.trim(),
            role = role.name,
            prodi = prodi.trim(),
            isActive = isActive,
            updatedAt = ClassMuUtils.currentWibTimestamp()
        )
        dao.updateUser(updated)
        return UserSaveResult.Success(updated.toDomain())
    }

    override suspend fun toggleUserActive(userId: String, bearerToken: String?): UserModel? {
        val existing = dao.getUserById(userId) ?: return null
        val nextActive = !existing.isActive
        val updated = existing.copy(
            isActive = nextActive,
            updatedAt = ClassMuUtils.currentWibTimestamp()
        )
        dao.updateUser(updated)

        if (!bearerToken.isNullOrBlank()) {
            runCatching {
                apiService.toggleUserStatus(
                    bearerToken = "Bearer $bearerToken",
                    userId = userId,
                    request = ToggleUserStatusRequest(isActive = nextActive)
                )
            }
        }
        return updated.toDomain()
    }

    override suspend fun resetUserPassword(
        userId: String,
        newPassword: String,
        bearerToken: String?
    ): Boolean {
        val existing = dao.getUserById(userId) ?: return false
        dao.updateUser(
            existing.copy(
                passwordHash = newPassword,
                updatedAt = ClassMuUtils.currentWibTimestamp()
            )
        )
        if (!bearerToken.isNullOrBlank()) {
            runCatching {
                apiService.resetUserPassword(
                    bearerToken = "Bearer $bearerToken",
                    userId = userId,
                    request = ResetPasswordRequest(newPassword = newPassword)
                )
            }
        }
        return true
    }

    override suspend fun deleteUser(userId: String, bearerToken: String?) {
        val existing = dao.getUserById(userId)
        if (existing?.role == UserRole.MAHASISWA.name) {
            return
        }
        if (!bearerToken.isNullOrBlank()) {
            val response = runCatching {
                apiService.deleteUser("Bearer $bearerToken", userId)
            }.getOrNull()
            if (response != null && !response.isSuccessful) {
                return
            }
        }
        dao.deleteUserById(userId)
    }

    override suspend fun createBroadcast(
        dosen: UserModel,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        targetKelas: String,
        attachmentUri: String?,
        attachmentName: String?,
        bearerToken: String?
    ): BroadcastMessage {
        val cleanKelas = targetKelas.trim().uppercase().ifBlank { "ALL" }
        if (!bearerToken.isNullOrBlank()) {
            val uploadedUrl = if (!attachmentUri.isNullOrBlank() &&
                !attachmentUri.startsWith("http") &&
                !attachmentUri.startsWith("/")
            ) {
                runCatching { uploadImageHandler?.invoke(attachmentUri, bearerToken) }.getOrNull()
            } else {
                attachmentUri
            }
            val remoteCreated = runCatching {
                apiService.createBroadcast(
                    bearerToken = "Bearer $bearerToken",
                    request = BroadcastPayloadRequest(
                        idMk = course.idMk,
                        kelas = cleanKelas,
                        kategori = category.name,
                        judul = judul.trim(),
                        isiPesan = isi.trim(),
                        attachmentUri = uploadedUrl ?: attachmentUri,
                        attachmentName = attachmentName
                    )
                )
            }.getOrNull()
            if (remoteCreated != null) {
                val entity = remoteCreated.toEntity(System.currentTimeMillis()).copy(
                    kelas = remoteCreated.kelas.ifBlank { cleanKelas },
                    attachmentUri = remoteCreated.attachmentUri ?: attachmentUri,
                    attachmentName = remoteCreated.attachmentName ?: attachmentName
                )
                dao.insertBroadcast(entity)
                return entity.toDomain(emptySet())
            }
        }

        val message = BroadcastMessage(
            id = "bc-${UUID.randomUUID().toString().take(6)}",
            idMk = course.idMk,
            kodeMatkul = course.kode,
            namaMatkul = course.nama,
            kelas = cleanKelas,
            dosenId = dosen.id,
            namaDosen = dosen.nama,
            judul = judul.trim(),
            isi = isi.trim(),
            kategori = category,
            createdAt = ClassMuUtils.currentWibTimestamp(),
            updatedAt = null,
            attachmentUri = attachmentUri,
            attachmentName = attachmentName,
            readByUserIds = emptySet()
        )
        dao.insertBroadcast(message.toEntity(System.currentTimeMillis()))
        return message
    }

    override suspend fun updateBroadcast(
        messageId: String,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        targetKelas: String,
        attachmentUri: String?,
        attachmentName: String?,
        bearerToken: String?
    ): BroadcastMessage? {
        val existing = dao.getBroadcastById(messageId) ?: return null
        val cleanKelas = targetKelas.trim().uppercase().ifBlank { existing.kelas.ifBlank { "ALL" } }
        val updated = existing.copy(
            idMk = course.idMk,
            kodeMk = course.kode,
            namaMk = course.nama,
            kelas = cleanKelas,
            kategori = category.name,
            judul = judul.trim(),
            isiPesan = isi.trim(),
            attachmentUri = attachmentUri,
            attachmentName = attachmentName,
            updatedAt = ClassMuUtils.currentWibTimestamp()
        )
        dao.updateBroadcast(updated)

        if (!bearerToken.isNullOrBlank()) {
            val uploadedUrl = if (!attachmentUri.isNullOrBlank() &&
                !attachmentUri.startsWith("http") &&
                !attachmentUri.startsWith("/")
            ) {
                runCatching { uploadImageHandler?.invoke(attachmentUri, bearerToken) }.getOrNull()
            } else {
                attachmentUri
            }
            val resolvedAttachmentUri = uploadedUrl ?: attachmentUri
            val resolvedAttachmentName = if (resolvedAttachmentUri.isNullOrBlank()) null else attachmentName
            val remoteUpdated = runCatching {
                apiService.updateBroadcast(
                    bearerToken = "Bearer $bearerToken",
                    broadcastId = messageId,
                    request = BroadcastPayloadRequest(
                        idMk = course.idMk,
                        kelas = cleanKelas,
                        kategori = category.name,
                        judul = updated.judul,
                        isiPesan = updated.isiPesan,
                        attachmentUri = resolvedAttachmentUri ?: "",
                        attachmentName = resolvedAttachmentName ?: ""
                    )
                )
            }.getOrNull()
            if (remoteUpdated != null) {
                val synced = remoteUpdated.toEntity(existing.createdEpoch).copy(
                    kelas = remoteUpdated.kelas.ifBlank { cleanKelas },
                    attachmentUri = remoteUpdated.attachmentUri ?: resolvedAttachmentUri,
                    attachmentName = remoteUpdated.attachmentName ?: resolvedAttachmentName
                )
                dao.updateBroadcast(synced)
                return synced.toDomain(emptySet())
            }
        }
        return updated.toDomain(emptySet())
    }

    override suspend fun deleteBroadcast(messageId: String, bearerToken: String?) {
        dao.deleteBroadcastById(messageId)
        if (!bearerToken.isNullOrBlank()) {
            runCatching {
                apiService.deleteBroadcast("Bearer $bearerToken", messageId)
            }
        }
    }

    override suspend fun markBroadcastRead(
        messageId: String,
        userId: String,
        bearerToken: String?
    ) {
        val existing = dao.getReadReceipt(messageId, userId)
        dao.upsertReadReceipt(
            DetailBroadcastEntity(
                idDetail = "${messageId}_$userId",
                idPengumuman = messageId,
                idMahasiswa = userId,
                isRead = true,
                readAt = existing?.readAt ?: ClassMuUtils.currentWibTimestamp(),
                reaction = existing?.reaction
            )
        )
        if (!bearerToken.isNullOrBlank()) {
            runCatching {
                apiService.markBroadcastRead("Bearer $bearerToken", messageId)
            }
        }
    }

    override suspend fun markAllBroadcastsRead(
        userId: String,
        unreadMessageIds: List<String>,
        bearerToken: String?
    ) {
        if (unreadMessageIds.isEmpty()) return
        val now = ClassMuUtils.currentWibTimestamp()
        val receipts = unreadMessageIds.map { messageId ->
            val existing = dao.getReadReceipt(messageId, userId)
            DetailBroadcastEntity(
                idDetail = "${messageId}_$userId",
                idPengumuman = messageId,
                idMahasiswa = userId,
                isRead = true,
                readAt = existing?.readAt ?: now,
                reaction = existing?.reaction
            )
        }
        dao.upsertReadReceipts(receipts)

        if (!bearerToken.isNullOrBlank()) {
            unreadMessageIds.forEach { messageId ->
                runCatching {
                    apiService.markBroadcastRead("Bearer $bearerToken", messageId)
                }
            }
        }
    }

    override suspend fun toggleBroadcastReaction(
        messageId: String,
        userId: String,
        emoji: String,
        bearerToken: String?
    ) {
        val existing = dao.getReadReceipt(messageId, userId)
        val nextReaction = if (existing?.reaction == emoji) null else emoji
        dao.upsertReadReceipt(
            DetailBroadcastEntity(
                idDetail = "${messageId}_$userId",
                idPengumuman = messageId,
                idMahasiswa = userId,
                isRead = existing?.isRead ?: true,
                readAt = existing?.readAt ?: ClassMuUtils.currentWibTimestamp(),
                reaction = nextReaction
            )
        )
        if (!bearerToken.isNullOrBlank()) {
            val remoteReaction = runCatching {
                apiService.toggleReaction("Bearer $bearerToken", messageId, ReactionRequest(emoji))
            }.getOrNull()
            if (remoteReaction != null) {
                val activeReactorIds = remoteReaction.reactionsByUser.keys.toList()
                if (activeReactorIds.isEmpty()) {
                    dao.clearAllReactionsForBroadcast(messageId)
                } else {
                    dao.clearStaleReactions(messageId, activeReactorIds)
                    val syncedRows = remoteReaction.reactionsByUser.map { (reactorId, reactedEmoji) ->
                        val prev = dao.getReadReceipt(messageId, reactorId)
                        DetailBroadcastEntity(
                            idDetail = "${messageId}_$reactorId",
                            idPengumuman = messageId,
                            idMahasiswa = reactorId,
                            isRead = prev?.isRead ?: true,
                            readAt = prev?.readAt ?: ClassMuUtils.currentWibTimestamp(),
                            reaction = reactedEmoji
                        )
                    }
                    dao.upsertReadReceipts(syncedRows)
                }
            }
        }
    }

    override suspend fun addKrs(
        nim: String,
        kodeMk: String,
        kelas: String,
        bearerToken: String?
    ): Boolean {
        val cleanNim = nim.trim()
        val cleanKodeMk = kodeMk.trim()
        val cleanKelas = kelas.trim().uppercase()
        if (cleanNim.isBlank() || cleanKodeMk.isBlank() || cleanKelas.isBlank()) return false

        if (!bearerToken.isNullOrBlank()) {
            val remoteCreated = runCatching {
                apiService.createKrs(
                    bearerToken = "Bearer $bearerToken",
                    request = CreateKrsRequest(
                        nim = cleanNim,
                        kodeMk = cleanKodeMk,
                        kelas = cleanKelas
                    )
                )
            }.getOrNull() ?: return false
            dao.insertKrsEntries(listOf(remoteCreated.toEntity()))
            return true
        }

        dao.insertKrsEntries(
            listOf(
                KrsEntity(
                    idKrs = "krs-${UUID.randomUUID().toString().take(6)}",
                    idMahasiswa = cleanNim,
                    idMk = cleanKodeMk,
                    semester = "",
                    kelas = cleanKelas
                )
            )
        )
        return true
    }

    override suspend fun deleteKrs(
        krsId: String,
        bearerToken: String?
    ): Boolean {
        if (krsId.isBlank()) return false
        if (!bearerToken.isNullOrBlank()) {
            val response = runCatching {
                apiService.deleteKrs("Bearer $bearerToken", krsId)
            }.getOrNull()
            if (response != null && !response.isSuccessful) {
                return false
            }
        }
        dao.deleteKrsById(krsId)
        return true
    }

    override suspend fun addCourse(
        kodeMk: String,
        namaMk: String,
        semester: String,
        dosenNidn: String,
        bearerToken: String?
    ): Boolean {
        val cleanKode = kodeMk.trim().uppercase()
        val cleanNama = namaMk.trim()
        val cleanSemester = semester.trim()
        val cleanNidn = dosenNidn.trim()
        if (cleanKode.isBlank() || cleanNama.isBlank() || cleanSemester.isBlank() || cleanNidn.isBlank()) {
            return false
        }
        if (!bearerToken.isNullOrBlank()) {
            val created = runCatching {
                apiService.createCourse(
                    bearerToken = "Bearer $bearerToken",
                    request = CoursePayloadRequest(
                        kodeMk = cleanKode,
                        namaMk = cleanNama,
                        semester = cleanSemester,
                        nidn = cleanNidn
                    )
                )
            }.getOrNull() ?: return false
            dao.insertCourses(listOf(created.toEntity()))
            return true
        }
        return false
    }

    override suspend fun updateCourse(
        courseId: String,
        kodeMk: String,
        namaMk: String,
        semester: String,
        dosenNidn: String,
        bearerToken: String?
    ): Boolean {
        val cleanKode = kodeMk.trim().uppercase()
        val cleanNama = namaMk.trim()
        val cleanSemester = semester.trim()
        val cleanNidn = dosenNidn.trim()
        if (courseId.isBlank() || cleanKode.isBlank() || cleanNama.isBlank() || cleanSemester.isBlank() || cleanNidn.isBlank()) {
            return false
        }
        if (!bearerToken.isNullOrBlank()) {
            val updated = runCatching {
                apiService.updateCourse(
                    bearerToken = "Bearer $bearerToken",
                    courseId = courseId,
                    request = CoursePayloadRequest(
                        kodeMk = cleanKode,
                        namaMk = cleanNama,
                        semester = cleanSemester,
                        nidn = cleanNidn
                    )
                )
            }.getOrNull() ?: return false
            if (courseId != updated.idMk) {
                dao.deleteCourseById(courseId)
            }
            dao.insertCourses(listOf(updated.toEntity()))
            return true
        }
        return false
    }

    override suspend fun deleteCourse(
        courseId: String,
        bearerToken: String?
    ): Boolean {
        if (courseId.isBlank()) return false
        if (!bearerToken.isNullOrBlank()) {
            val response = runCatching {
                apiService.deleteCourse("Bearer $bearerToken", courseId)
            }.getOrNull()
            if (response == null || !response.isSuccessful) {
                return false
            }
        }
        dao.deleteCourseById(courseId)
        return true
    }

    private suspend fun syncRemoteBroadcastDetails(
        remoteBroadcasts: List<BroadcastDto>,
        currentUserId: String?
    ) {
        if (remoteBroadcasts.isEmpty()) {
            dao.deleteAllBroadcasts()
            return
        }
        val keepIds = remoteBroadcasts.map { it.idPengumuman }
        dao.deleteBroadcastsNotIn(keepIds)

        val now = System.currentTimeMillis()
        dao.insertBroadcasts(
            remoteBroadcasts.mapIndexed { idx, dto ->
                dto.toEntity(createdEpoch = now - idx)
            }
        )

        val detailRows = mutableListOf<DetailBroadcastEntity>()
        for (dto in remoteBroadcasts) {
            val activeReactorIds = dto.reactionsByUser.keys.toList()
            if (activeReactorIds.isEmpty()) {
                dao.clearAllReactionsForBroadcast(dto.idPengumuman)
            } else {
                dao.clearStaleReactions(dto.idPengumuman, activeReactorIds)
            }

            for ((reactorUserId, emoji) in dto.reactionsByUser) {
                val existing = dao.getReadReceipt(dto.idPengumuman, reactorUserId)
                val isCurrentUser = currentUserId != null && reactorUserId == currentUserId
                detailRows.add(
                    DetailBroadcastEntity(
                        idDetail = "${dto.idPengumuman}_$reactorUserId",
                        idPengumuman = dto.idPengumuman,
                        idMahasiswa = reactorUserId,
                        isRead = if (isCurrentUser) (dto.isRead || existing?.isRead == true) else true,
                        readAt = if (isCurrentUser) (dto.readAt ?: existing?.readAt) else existing?.readAt,
                        reaction = emoji
                    )
                )
            }
            if (currentUserId != null && !dto.reactionsByUser.containsKey(currentUserId) && dto.isRead) {
                val existing = dao.getReadReceipt(dto.idPengumuman, currentUserId)
                detailRows.add(
                    DetailBroadcastEntity(
                        idDetail = "${dto.idPengumuman}_$currentUserId",
                        idPengumuman = dto.idPengumuman,
                        idMahasiswa = currentUserId,
                        isRead = true,
                        readAt = dto.readAt ?: existing?.readAt,
                        reaction = null
                    )
                )
            }
        }
        if (detailRows.isNotEmpty()) {
            dao.upsertReadReceipts(detailRows)
        }
    }
}
