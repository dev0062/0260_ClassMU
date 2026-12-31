package com.example.projectpam.model.usecase.admin

import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.model.repository.ClassMuRepository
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
        bearerToken: String? = null,
        courseAssignments: List<CourseAssignmentInput>? = null
    ): UserSaveResult {
        val cleanName = nama.trim()
        val cleanId = nomorInduk.trim()
        val cleanEmail = email.trim()

        if (!ClassMuUtils.isValidFullName(cleanName) ||
            !ClassMuUtils.isValidNomorInduk(role, cleanId) ||
            !ClassMuUtils.isValidUmyEmail(role, cleanEmail)
        ) {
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
            bearerToken = bearerToken,
            courseAssignments = courseAssignments
        )
    }
}
