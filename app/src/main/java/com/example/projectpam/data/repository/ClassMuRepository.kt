package com.example.projectpam.data.repository

import com.example.projectpam.data.local.DummyData
import com.example.projectpam.data.local.room.ClassMuDao
import com.example.projectpam.data.local.room.DetailBroadcastEntity
import com.example.projectpam.data.local.room.InfoPengumumanEntity
import com.example.projectpam.data.local.room.KrsEntity
import com.example.projectpam.data.local.room.MataKuliahEntity
import com.example.projectpam.data.local.room.UserEntity
import com.example.projectpam.data.model.BroadcastCategory
import com.example.projectpam.data.model.BroadcastMessage
import com.example.projectpam.data.model.CourseInfo
import com.example.projectpam.data.model.KrsEntry
import com.example.projectpam.data.model.UserModel
import com.example.projectpam.data.model.UserRole
import com.example.projectpam.data.remote.BroadcastPayloadRequest
import com.example.projectpam.data.remote.ServiceApiClassMu
import com.example.projectpam.utils.ClassMuUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.UUID

sealed interface AuthResult {
    data class Success(val user: UserModel, val token: String) : AuthResult
    data object EmptyFields : AuthResult
    data object InvalidCredentials : AuthResult
    data object AccountInactive : AuthResult
}

sealed interface UserSaveResult {
    data class Success(val user: UserModel) : UserSaveResult
    data object DuplicateIdentifier : UserSaveResult
    data object DuplicateEmail : UserSaveResult
}

/**
 * Kontrak Repository ClassMU (selaras pola RepositoriSiswa Praktikum 8 & 10).
 */
interface ClassMuRepository {
    suspend fun ensureSeedDataIfEmpty()

    fun observeUsers(): Flow<List<UserModel>>
    fun observeCourses(): Flow<List<CourseInfo>>
    fun observeKrs(): Flow<List<KrsEntry>>
    fun observeBroadcasts(): Flow<List<BroadcastMessage>>

    suspend fun getUserById(userId: String): UserModel?
    suspend fun authenticate(identifier: String, password: String): AuthResult
    suspend fun syncFromServerIfAvailable(bearerToken: String?): Boolean

    suspend fun addUser(
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean
    ): UserSaveResult

    suspend fun updateUser(
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean
    ): UserSaveResult

    suspend fun toggleUserActive(userId: String): UserModel?
    suspend fun resetUserPassword(userId: String, newPassword: String): Boolean
    suspend fun deleteUser(userId: String)

    suspend fun createBroadcast(
        dosen: UserModel,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        bearerToken: String? = null
    ): BroadcastMessage

    suspend fun updateBroadcast(
        messageId: String,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        bearerToken: String? = null
    ): BroadcastMessage?

    suspend fun deleteBroadcast(messageId: String, bearerToken: String? = null)
    suspend fun markBroadcastRead(messageId: String, userId: String)
    suspend fun markAllBroadcastsRead(userId: String)
}

/**
 * Implementasi Offline-First Repository:
 * - Room Database (SQLite) menyimpan seluruh data secara permanen & mendukung akses offline (REQ-MHS-5).
 * - Retrofit API siap menyinkronkan data dengan Backend REST API PostgreSQL saat server tersedia.
 */
class OfflineFirstClassMuRepository(
    private val dao: ClassMuDao,
    private val apiService: ServiceApiClassMu
) : ClassMuRepository {

    override suspend fun ensureSeedDataIfEmpty() {
        if (dao.countUsers() > 0) return

        dao.insertUsers(DummyData.initialUsers.map { it.toEntity() })
        dao.insertCourses(DummyData.initialCourses.map { it.toEntity() })
        dao.insertKrsEntries(DummyData.initialKrs.map { it.toEntity() })

        val now = System.currentTimeMillis()
        val broadcastEntities = DummyData.initialBroadcasts.mapIndexed { idx, msg ->
            msg.toEntity(createdEpoch = now - (idx * 3_600_000L))
        }
        dao.insertBroadcasts(broadcastEntities)

        val readReceipts = DummyData.initialBroadcasts.flatMap { msg ->
            msg.readByUserIds.map { userId ->
                DetailBroadcastEntity(
                    idDetail = "${msg.id}_$userId",
                    idPengumuman = msg.id,
                    idMahasiswa = userId,
                    isRead = true,
                    readAt = msg.createdAt
                )
            }
        }
        if (readReceipts.isNotEmpty()) {
            dao.upsertReadReceipts(readReceipts)
        }
    }

    override fun observeUsers(): Flow<List<UserModel>> =
        dao.observeAllUsers().map { list -> list.map { it.toModel() } }

    override fun observeCourses(): Flow<List<CourseInfo>> =
        dao.observeAllCourses().map { list -> list.map { it.toModel() } }

    override fun observeKrs(): Flow<List<KrsEntry>> =
        dao.observeAllKrs().map { list -> list.map { it.toModel() } }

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
                entity.toModel(readByUserIds = readMap[entity.idPengumuman].orEmpty())
            }
        }

    override suspend fun getUserById(userId: String): UserModel? =
        dao.getUserById(userId)?.toModel()

    override suspend fun authenticate(identifier: String, password: String): AuthResult {
        val cleanId = identifier.trim()
        val cleanPass = password.trim()
        if (cleanId.isEmpty() || cleanPass.isEmpty()) {
            return AuthResult.EmptyFields
        }

        val entity = dao.findUserByIdentifier(cleanId) ?: return AuthResult.InvalidCredentials
        if (entity.passwordHash != cleanPass) {
            return AuthResult.InvalidCredentials
        }
        if (!entity.isActive) {
            return AuthResult.AccountInactive
        }

        val localToken = "local-jwt-${entity.idUser}"
        return AuthResult.Success(user = entity.toModel(), token = localToken)
    }

    override suspend fun syncFromServerIfAvailable(bearerToken: String?): Boolean {
        val authHeader = bearerToken?.let { "Bearer $it" } ?: return false
        return runCatching {
            val remoteBroadcasts = apiService.getBroadcasts(authHeader)
            if (remoteBroadcasts.isNotEmpty()) {
                val now = System.currentTimeMillis()
                dao.insertBroadcasts(
                    remoteBroadcasts.mapIndexed { idx, dto ->
                        InfoPengumumanEntity(
                            idPengumuman = dto.idPengumuman,
                            idMk = dto.idMk,
                            kodeMk = dto.kodeMk,
                            namaMk = dto.namaMk,
                            kelas = dto.kelas,
                            idDosen = dto.idDosen,
                            namaDosen = dto.namaDosen,
                            judul = dto.judul,
                            isiPesan = dto.isiPesan,
                            kategori = dto.kategori,
                            createdAt = dto.createdAt,
                            updatedAt = dto.updatedAt,
                            createdEpoch = now - idx
                        )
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

        val existing = dao.getUserById(userId) ?: return UserSaveResult.DuplicateIdentifier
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
        return UserSaveResult.Success(updated.toModel())
    }

    override suspend fun toggleUserActive(userId: String): UserModel? {
        val existing = dao.getUserById(userId) ?: return null
        val updated = existing.copy(
            isActive = !existing.isActive,
            updatedAt = ClassMuUtils.currentWibTimestamp()
        )
        dao.updateUser(updated)
        return updated.toModel()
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
        return updated.toModel(emptySet())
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

    override suspend fun markAllBroadcastsRead(userId: String) {
        val takenCourseIds = dao.getKrsForMahasiswa(userId).map { it.idMk }.toSet()
        val now = ClassMuUtils.currentWibTimestamp()
        val receipts = mutableListOf<DetailBroadcastEntity>()
        // Ambil dari observe tidak diperlukan; simpan lewat daftar KRS
        // Diisi oleh ViewModel dengan daftar broadcast aktif
        if (takenCourseIds.isEmpty()) return
        dao.upsertReadReceipts(receipts.filter { it.readAt == now })
    }
}

private fun UserModel.toEntity(): UserEntity = UserEntity(
    idUser = id,
    nomorInduk = nomorInduk,
    namaLengkap = nama,
    email = email,
    passwordHash = password,
    role = role.name,
    prodi = prodi,
    isActive = isActive,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun UserEntity.toModel(): UserModel = UserModel(
    id = idUser,
    nomorInduk = nomorInduk,
    nama = namaLengkap,
    email = email,
    password = passwordHash,
    role = runCatching { UserRole.valueOf(role) }.getOrDefault(UserRole.MAHASISWA),
    prodi = prodi,
    isActive = isActive,
    createdAt = createdAt,
    updatedAt = updatedAt
)

private fun CourseInfo.toEntity(): MataKuliahEntity = MataKuliahEntity(
    idMk = idMk,
    kodeMk = kode,
    namaMk = nama,
    kelas = kelas,
    idDosen = idDosen,
    namaDosen = namaDosen,
    jadwal = jadwal,
    ruang = ruang,
    semester = semester
)

private fun MataKuliahEntity.toModel(): CourseInfo = CourseInfo(
    idMk = idMk,
    kode = kodeMk,
    nama = namaMk,
    kelas = kelas,
    idDosen = idDosen,
    namaDosen = namaDosen,
    jadwal = jadwal,
    ruang = ruang,
    semester = semester
)

private fun KrsEntry.toEntity(): KrsEntity = KrsEntity(
    idKrs = idKrs,
    idMahasiswa = idMahasiswa,
    idMk = idMk,
    semester = semester
)

private fun KrsEntity.toModel(): KrsEntry = KrsEntry(
    idKrs = idKrs,
    idMahasiswa = idMahasiswa,
    idMk = idMk,
    semester = semester
)

private fun BroadcastMessage.toEntity(createdEpoch: Long): InfoPengumumanEntity = InfoPengumumanEntity(
    idPengumuman = id,
    idMk = idMk,
    kodeMk = kodeMatkul,
    namaMk = namaMatkul,
    kelas = kelas,
    idDosen = dosenId,
    namaDosen = namaDosen,
    judul = judul,
    isiPesan = isi,
    kategori = kategori.name,
    createdAt = createdAt,
    updatedAt = updatedAt,
    createdEpoch = createdEpoch
)

private fun InfoPengumumanEntity.toModel(readByUserIds: Set<String>): BroadcastMessage = BroadcastMessage(
    id = idPengumuman,
    idMk = idMk,
    kodeMatkul = kodeMk,
    namaMatkul = namaMk,
    kelas = kelas,
    dosenId = idDosen,
    namaDosen = namaDosen,
    judul = judul,
    isi = isiPesan,
    kategori = runCatching { BroadcastCategory.valueOf(kategori) }.getOrDefault(BroadcastCategory.UMUM),
    createdAt = createdAt,
    updatedAt = updatedAt,
    readByUserIds = readByUserIds
)
