package com.example.projectpam.domain.usecase.admin

import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.model.UserSaveResult
import com.example.projectpam.domain.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils

/**
 * Use Case Ubah Data User oleh Admin (REQ-ADM-4).
 */
class UpdateUserUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String? = null
    ): UserSaveResult {
        val cleanName = nama.trim()
        val cleanId = nomorInduk.trim()
        val cleanEmail = email.trim()

        if (cleanName.isEmpty() || cleanId.isEmpty() || !ClassMuUtils.isValidEmail(cleanEmail)) {
            return UserSaveResult.InvalidInput
        }

        return repository.updateUser(
            userId = userId,
            nama = cleanName,
            nomorInduk = cleanId,
            email = cleanEmail,
            role = role,
            prodi = prodi.trim(),
            isActive = isActive,
            bearerToken = bearerToken
        )
    }
}
