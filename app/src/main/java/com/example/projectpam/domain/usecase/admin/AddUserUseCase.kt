package com.example.projectpam.domain.usecase.admin

import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.model.UserSaveResult
import com.example.projectpam.domain.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils

/**
 * Use Case Tambah User oleh Admin (REQ-ADM-3).
 * Memvalidasi input wajib, format email, panjang password awal, serta anti-duplikat NIM/NIDN & email.
 */
class AddUserUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        bearerToken: String? = null
    ): UserSaveResult {
        val cleanName = nama.trim()
        val cleanId = nomorInduk.trim()
        val cleanEmail = email.trim()
        val cleanPass = password.trim()

        if (cleanName.isEmpty() || cleanId.isEmpty() || !ClassMuUtils.isValidEmail(cleanEmail)) {
            return UserSaveResult.InvalidInput
        }
        if (cleanPass.length < ClassMuUtils.MIN_PASSWORD_LENGTH) {
            return UserSaveResult.InvalidInput
        }

        return repository.addUser(
            nama = cleanName,
            nomorInduk = cleanId,
            email = cleanEmail,
            password = cleanPass,
            role = role,
            prodi = prodi.trim(),
            isActive = isActive,
            bearerToken = bearerToken
        )
    }
}
