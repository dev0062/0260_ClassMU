package com.example.projectpam.model.usecase.auth

import com.example.projectpam.model.domain.SessionState
import com.example.projectpam.model.repository.SessionRepository
import kotlinx.coroutines.flow.Flow

/**
 * Mengamati state sesi login dan status onboarding secara reaktif.
 */
class ObserveSessionUseCase(
    private val sessionRepository: SessionRepository
) {
    operator fun invoke(): Flow<SessionState> = sessionRepository.sessionFlow
}
