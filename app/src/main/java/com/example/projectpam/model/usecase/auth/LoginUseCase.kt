package com.example.projectpam.model.usecase.auth

import com.example.projectpam.model.domain.AuthResult
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.model.repository.SessionRepository

/**
 * Use Case Login & Penyimpanan Sesi (REQ-AUTH-1 s/d REQ-AUTH-4).
 */
class LoginUseCase(
    private val repository: ClassMuRepository,
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke(identifier: String, password: String): AuthResult {
        val cleanId = identifier.trim()
        val cleanPass = password.trim()
        if (cleanId.isEmpty() || cleanPass.isEmpty()) {
            return AuthResult.EmptyFields
        }

        val result = repository.authenticate(cleanId, cleanPass)
        if (result is AuthResult.Success) {
            sessionRepository.saveUserSession(
                userId = result.user.id,
                token = result.token
            )
        }
        return result
    }
}
