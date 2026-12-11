package com.example.projectpam.domain.repository

import com.example.projectpam.domain.model.AuthResult
import com.example.projectpam.domain.model.BroadcastCategory
import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.KrsEntry
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.model.UserSaveResult
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak Repository Domain ClassMU (Dependency Inversion Principle).
 * Lapisan domain hanya bergantung pada interface ini, sedangkan implementasi
 * Room + Retrofit berada pada lapisan data.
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
    suspend fun markAllBroadcastsRead(userId: String, unreadMessageIds: List<String>)
}
