package com.example.projectpam.domain.usecase.dosen

import com.example.projectpam.domain.model.BroadcastActionResult
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.repository.ClassMuRepository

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
