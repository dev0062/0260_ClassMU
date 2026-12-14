package com.example.projectpam.domain.usecase.admin

import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.repository.ClassMuRepository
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
