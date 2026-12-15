package com.example.projectpam.model.usecase.admin

import com.example.projectpam.model.domain.UserDeleteResult
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.repository.ClassMuRepository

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
