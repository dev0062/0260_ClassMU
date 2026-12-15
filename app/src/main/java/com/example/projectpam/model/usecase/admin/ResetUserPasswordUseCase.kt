package com.example.projectpam.model.usecase.admin

import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.utils.ClassMuUtils

/**
 * Use Case Reset Kata Sandi User oleh Admin (REQ-ADM-4).
 */
class ResetUserPasswordUseCase(
    private val repository: ClassMuRepository
) {
    suspend operator fun invoke(
        actor: UserModel,
        targetUserId: String,
        newPassword: String,
        bearerToken: String? = null
    ): Boolean {
        if (actor.role != UserRole.ADMIN) return false
        val cleanPass = newPassword.trim()
        if (cleanPass.length < ClassMuUtils.MIN_PASSWORD_LENGTH) return false
        return repository.resetUserPassword(targetUserId, cleanPass, bearerToken)
    }
}
