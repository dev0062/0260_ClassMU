package com.example.projectpam.model.repository

import com.example.projectpam.model.domain.AuthResult
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.CsvImportResult
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserDeleteResult
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak Repository Domain ClassMU (Dependency Inversion Principle).
 * Lapisan domain hanya bergantung pada interface ini, sedangkan implementasi
 * Room + Retrofit berada pada lapisan data.
 */
interface ClassMuRepository {
    fun observeUsers(): Flow<List<UserModel>>
    fun observeCourses(): Flow<List<CourseInfo>>
    fun observeKrs(): Flow<List<KrsEntry>>
    fun observeBroadcasts(): Flow<List<BroadcastMessage>>

    suspend fun getUserById(userId: String): UserModel?
    suspend fun authenticate(identifier: String, password: String): AuthResult
    suspend fun syncFromServerIfAvailable(bearerToken: String?, currentUser: UserModel? = null): Boolean

    suspend fun addUser(
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String? = null,
        kodeMk: String? = null,
        namaMk: String? = null,
        semester: String? = null,
        kelas: String? = null,
        courseAssignments: List<CourseAssignmentInput> = emptyList()
    ): UserSaveResult

    suspend fun updateUser(
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String? = null,
        courseAssignments: List<CourseAssignmentInput>? = null
    ): UserSaveResult

    suspend fun importUsersCsv(
        csvText: String,
        defaultRole: UserRole? = null,
        bearerToken: String? = null
    ): CsvImportResult? = null

    suspend fun toggleUserActive(userId: String, bearerToken: String? = null): UserModel?
    suspend fun resetUserPassword(userId: String, newPassword: String, bearerToken: String? = null): Boolean
    suspend fun deleteUser(userId: String, bearerToken: String? = null): UserDeleteResult

    suspend fun createBroadcast(
        dosen: UserModel,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        targetKelas: String = "",
        attachmentUri: String? = null,
        attachmentName: String? = null,
        bearerToken: String? = null
    ): BroadcastMessage?

    suspend fun updateBroadcast(
        messageId: String,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        targetKelas: String = "",
        attachmentUri: String? = null,
        attachmentName: String? = null,
        bearerToken: String? = null
    ): BroadcastMessage?

    suspend fun deleteBroadcast(messageId: String, bearerToken: String? = null): Boolean
    suspend fun markBroadcastRead(messageId: String, userId: String, bearerToken: String? = null)
    suspend fun markAllBroadcastsRead(
        userId: String,
        unreadMessageIds: List<String>,
        bearerToken: String? = null
    )
    suspend fun toggleBroadcastReaction(
        messageId: String,
        userId: String,
        emoji: String,
        bearerToken: String? = null
    )

    suspend fun clearLocalSessionData(
        bearerToken: String? = null,
        courses: List<CourseInfo> = emptyList()
    ) = Unit

    suspend fun updatePushNotificationSubscription(
        enabled: Boolean,
        user: UserModel,
        courses: List<CourseInfo>,
        bearerToken: String? = null
    ) = Unit
}
