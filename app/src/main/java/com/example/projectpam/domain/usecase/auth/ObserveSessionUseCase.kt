package com.example.projectpam.domain.usecase.auth

import com.example.projectpam.domain.model.SessionState
import com.example.projectpam.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow

/**
 * Mengamati state sesi login dan status onboarding secara reaktif.
 */
class ObserveSessionUseCase(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): Flow<SessionState> = sessionRepository.sessionFlow
}
