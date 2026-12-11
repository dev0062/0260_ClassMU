package com.example.projectpam.domain.usecase.auth

import com.example.projectpam.domain.repository.SessionRepository

/**
 * Use Case Logout (REQ-AUTH-5): menghapus sesi login pada perangkat lokal.
 */
class LogoutUseCase(
    private val sessionRepository: SessionRepository
) {
    suspend operator fun invoke() {
        sessionRepository.clearUserSession()
    }
}
