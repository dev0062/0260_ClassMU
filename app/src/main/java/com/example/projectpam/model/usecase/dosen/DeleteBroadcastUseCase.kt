package com.example.projectpam.model.usecase.dosen

import com.example.projectpam.model.domain.BroadcastActionResult
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.repository.ClassMuRepository

/**
 * Use Case Hapus Broadcast oleh Dosen (REQ-DSN-5).
 */
class DeleteBroadcastUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        dosen: UserModel,
        messageId: String,
        bearerToken: String? = null
    ): BroadcastActionResult {
        if (dosen.role != UserRole.DOSEN) {
            return BroadcastActionResult.UnauthorizedRole
        }
        repository.deleteBroadcast(messageId, bearerToken)
        return BroadcastActionResult.Success()
    }
}
