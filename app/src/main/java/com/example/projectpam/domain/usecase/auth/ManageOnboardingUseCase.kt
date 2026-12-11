package com.example.projectpam.domain.usecase.auth

import com.example.projectpam.domain.repository.SessionRepository

/**
 * Use Case In-App Onboarding 3 halaman (SRS Bab 2.6: User Documentation).
 */
class ManageOnboardingUseCase(
    private val sessionRepository: SessionRepository
) {
    suspend fun complete() {
        sessionRepository.setOnboardingCompleted(true)
    }

    suspend fun reopen() {
        sessionRepository.setOnboardingCompleted(false)
    }
}
