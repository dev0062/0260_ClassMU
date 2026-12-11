package com.example.projectpam.domain.repository

import com.example.projectpam.domain.model.SessionState
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak Repository Sesi Lokal (abstraksi DataStore Preferences pada lapisan domain).
 */
interface SessionRepository {
    val sessionFlow: Flow<SessionState>

    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun saveUserSession(userId: String, token: String)
    suspend fun clearUserSession()
}
