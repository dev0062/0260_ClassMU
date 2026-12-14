package com.example.projectpam.domain.usecase.admin

import com.example.projectpam.domain.model.UserDeleteResult
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.repository.ClassMuRepository

/**
 * Use Case Hapus User oleh Admin (REQ-ADM-5).
 * Menegakkan aturan SRS agar Admin tidak dapat menghapus akunnya sendiri yang sedang aktif.
 */
class DeleteUserUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        actor: UserModel,
        targetUserId: String,
        bearerToken: String? = null
    ): UserDeleteResult {
        if (actor.role != UserRole.ADMIN) {
            return UserDeleteResult.Unauthorized
        }
        if (actor.id == targetUserId) {
            return UserDeleteResult.CannotDeleteSelf
        }
        repository.deleteUser(targetUserId, bearerToken)
        return UserDeleteResult.Success
    }
}
