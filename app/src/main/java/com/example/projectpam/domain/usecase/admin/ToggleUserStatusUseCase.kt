package com.example.projectpam.domain.usecase.admin

import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.repository.ClassMuRepository

/**
 * Use Case Ubah Status Aktif/Nonaktif User (REQ-ADM-4 & SRS 5.2 Soft Delete).
 * Mencegah Admin menonaktifkan akunnya sendiri yang sedang aktif digunakan.
 */
class ToggleUserStatusUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        actor: UserModel,
        targetUserId: String,
        bearerToken: String? = null
    ): UserModel? {
        if (actor.role != UserRole.ADMIN || actor.id == targetUserId) {
            return null
        }
        return repository.toggleUserActive(targetUserId, bearerToken)
    }
}
