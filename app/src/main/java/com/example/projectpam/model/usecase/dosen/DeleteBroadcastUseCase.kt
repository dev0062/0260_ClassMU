package com.example.projectpam.model.usecase.dosen

import com.example.projectpam.model.domain.AccountInactiveException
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
        if (!dosen.isActive) {
            return BroadcastActionResult.AccountInactive
        }
        return try {
            if (repository.deleteBroadcast(messageId, bearerToken)) {
                BroadcastActionResult.Success()
            } else {
                BroadcastActionResult.Failed
            }
        } catch (_: AccountInactiveException) {
            BroadcastActionResult.AccountInactive
        }
    }
}
