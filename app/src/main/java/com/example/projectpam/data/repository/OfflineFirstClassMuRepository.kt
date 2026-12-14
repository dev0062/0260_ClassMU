package com.example.projectpam.data.repository

import com.example.projectpam.data.local.room.ClassMuDao
import com.example.projectpam.data.local.room.DetailBroadcastEntity
import com.example.projectpam.data.local.room.KrsEntity
import com.example.projectpam.data.mapper.toDomain
import com.example.projectpam.data.mapper.toEntity
import com.example.projectpam.data.remote.BroadcastPayloadRequest
import com.example.projectpam.data.remote.LoginRequest
import com.example.projectpam.data.remote.ServiceApiClassMu
import com.example.projectpam.domain.model.AuthResult
import com.example.projectpam.domain.model.BroadcastCategory
import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.KrsEntry
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.model.UserSaveResult
import com.example.projectpam.domain.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import retrofit2.HttpException
import java.util.UUID

/**
 * Implementasi Offline-First Repository (Lapisan Data -> implementasi kontrak Domain):
 * - Room Database (SQLite) menyimpan seluruh data secara lokal untuk dukungan offline (REQ-MHS-5).
 * - Retrofit API menyinkronkan data dengan Backend REST API PostgreSQL saat server tersedia.
 */
class OfflineFirstClassMuRepository(
    private val dao: ClassMuDao,
    private val apiService: ServiceApiClassMu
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

            broadcasts.map { entity ->
                entity.toDomain(readByUserIds = readMap[entity.idPengumuman].orEmpty())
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

        // Autentikasi utama ke Backend REST API PostgreSQL;
        // bila server tidak terjangkau (offline), fallback ke cache lokal Room (SRS 5.4).
        val remoteAttempt = runCatching {
            apiService.login(LoginRequest(nomorInduk = cleanId, password = cleanPass))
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

        val entity = dao.findUserByIdentifier(cleanId) ?: return AuthResult.InvalidCredentials
        if (entity.passwordHash != cleanPass) {
            return AuthResult.InvalidCredentials
        }
        if (!entity.isActive) {
            return AuthResult.AccountInactive
        }

        val localToken = "local-jwt-${entity.idUser}"
        return AuthResult.Success(user = entity.toDomain(), token = localToken)
    }

    private suspend fun syncAfterLogin(user: UserModel, bearerToken: String) {
        val authHeader = "Bearer $bearerToken"
        runCatching {
            when (user.role) {
                UserRole.ADMIN -> {
                    val remoteUsers = apiService.getUsers(authHeader)
                    if (remoteUsers.isNotEmpty()) {
                        dao.insertUsers(remoteUsers.map { it.toEntity() })
                    }
                }
                UserRole.DOSEN, UserRole.MAHASISWA -> {
                    val remoteCourses = apiService.getCourses(authHeader)
                    if (remoteCourses.isNotEmpty()) {
                        dao.insertCourses(remoteCourses.map { it.toEntity() })
                        if (user.role == UserRole.MAHASISWA) {
                            val krsEntries = remoteCourses.map { course ->
                                KrsEntity(
                                    idKrs = "krs_${user.id}_${course.idMk}",
                                    idMahasiswa = user.id,
                                    idMk = course.idMk,
                                    semester = course.semester
                                )
                            }
                            dao.insertKrsEntries(krsEntries)
                        }
                    }

                    val remoteBroadcasts = apiService.getBroadcasts(authHeader)
                    if (remoteBroadcasts.isNotEmpty()) {
                        val now = System.currentTimeMillis()
                        dao.insertBroadcasts(
                            remoteBroadcasts.mapIndexed { idx, dto ->
                                dto.toEntity(createdEpoch = now - idx)
                            }
                        )
                    }
                }
            }
        }
    }

    override suspend fun syncFromServerIfAvailable(bearerToken: String?): Boolean {
        val authHeader = bearerToken?.let { "Bearer $it" } ?: return false
        return runCatching {
            runCatching {
                val remoteUsers = apiService.getUsers(authHeader)
                if (remoteUsers.isNotEmpty()) {
                    dao.insertUsers(remoteUsers.map { it.toEntity() })
                }
            }
            val remoteCourses = apiService.getCourses(authHeader)
            if (remoteCourses.isNotEmpty()) {
                dao.insertCourses(remoteCourses.map { it.toEntity() })
            }

            val remoteBroadcasts = apiService.getBroadcasts(authHeader)
            if (remoteBroadcasts.isNotEmpty()) {
                val now = System.currentTimeMillis()
                dao.insertBroadcasts(
                    remoteBroadcasts.mapIndexed { idx, dto ->
                        dto.toEntity(createdEpoch = now - idx)
                    }
                )
            }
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
        isActive: Boolean
    ): UserSaveResult {
        if (dao.countByNomorInduk(nomorInduk.trim()) > 0) {
            return UserSaveResult.DuplicateIdentifier
        }
        if (dao.countByEmail(email.trim()) > 0) {
            return UserSaveResult.DuplicateEmail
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
        isActive: Boolean
    ): UserSaveResult {
        if (dao.countByNomorInduk(nomorInduk.trim(), excludeId = userId) > 0) {
            return UserSaveResult.DuplicateIdentifier
        }
        if (dao.countByEmail(email.trim(), excludeId = userId) > 0) {
            return UserSaveResult.DuplicateEmail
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

    override suspend fun toggleUserActive(userId: String): UserModel? {
        val existing = dao.getUserById(userId) ?: return null
        val updated = existing.copy(
            isActive = !existing.isActive,
            updatedAt = ClassMuUtils.currentWibTimestamp()
        )
        dao.updateUser(updated)
        return updated.toDomain()
    }

    override suspend fun resetUserPassword(userId: String, newPassword: String): Boolean {
        val existing = dao.getUserById(userId) ?: return false
        dao.updateUser(
            existing.copy(
                passwordHash = newPassword,
                updatedAt = ClassMuUtils.currentWibTimestamp()
            )
        )
        return true
    }

    override suspend fun deleteUser(userId: String) {
        dao.deleteUserById(userId)
    }

    override suspend fun createBroadcast(
        dosen: UserModel,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        bearerToken: String?
    ): BroadcastMessage {
        val message = BroadcastMessage(
            id = "bc-${UUID.randomUUID().toString().take(6)}",
            idMk = course.idMk,
            kodeMatkul = course.kode,
            namaMatkul = course.nama,
            kelas = course.kelas,
            dosenId = dosen.id,
            namaDosen = dosen.nama,
            judul = judul.trim(),
            isi = isi.trim(),
            kategori = category,
            createdAt = ClassMuUtils.currentWibTimestamp(),
            updatedAt = null,
            readByUserIds = emptySet()
        )
        dao.insertBroadcast(message.toEntity(System.currentTimeMillis()))

        // Sinkronisasi opsional ke REST API PostgreSQL jika server aktif
        if (!bearerToken.isNullOrBlank()) {
            runCatching {
                apiService.createBroadcast(
                    bearerToken = "Bearer $bearerToken",
                    request = BroadcastPayloadRequest(
                        idMk = course.idMk,
                        kategori = category.name,
                        judul = message.judul,
                        isiPesan = message.isi
                    )
                )
            }
        }
        return message
    }

    override suspend fun updateBroadcast(
        messageId: String,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        bearerToken: String?
    ): BroadcastMessage? {
        val existing = dao.getBroadcastById(messageId) ?: return null
        val updated = existing.copy(
            idMk = course.idMk,
            kodeMk = course.kode,
            namaMk = course.nama,
            kelas = course.kelas,
            kategori = category.name,
            judul = judul.trim(),
            isiPesan = isi.trim(),
            updatedAt = ClassMuUtils.currentWibTimestamp()
        )
        dao.updateBroadcast(updated)

        if (!bearerToken.isNullOrBlank()) {
            runCatching {
                apiService.updateBroadcast(
                    bearerToken = "Bearer $bearerToken",
                    broadcastId = messageId,
                    request = BroadcastPayloadRequest(
                        idMk = course.idMk,
                        kategori = category.name,
                        judul = updated.judul,
                        isiPesan = updated.isiPesan
                    )
                )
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

    override suspend fun markBroadcastRead(messageId: String, userId: String) {
        dao.upsertReadReceipt(
            DetailBroadcastEntity(
                idDetail = "${messageId}_$userId",
                idPengumuman = messageId,
                idMahasiswa = userId,
                isRead = true,
                readAt = ClassMuUtils.currentWibTimestamp()
            )
        )
    }

    override suspend fun markAllBroadcastsRead(userId: String, unreadMessageIds: List<String>) {
        if (unreadMessageIds.isEmpty()) return
        val now = ClassMuUtils.currentWibTimestamp()
        val receipts = unreadMessageIds.map { messageId ->
            DetailBroadcastEntity(
                idDetail = "${messageId}_$userId",
                idPengumuman = messageId,
                idMahasiswa = userId,
                isRead = true,
                readAt = now
            )
        }
        dao.upsertReadReceipts(receipts)
    }
}
