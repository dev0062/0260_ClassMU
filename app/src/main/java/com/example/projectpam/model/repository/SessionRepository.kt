package com.example.projectpam.model.repository

import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.SessionState
import kotlinx.coroutines.flow.Flow

/**
 * Kontrak Repository Sesi Lokal (abstraksi DataStore Preferences pada lapisan domain).
 */
interface SessionRepository {
    val sessionFlow: Flow<SessionState>

    suspend fun setOnboardingCompleted(completed: Boolean)
    suspend fun setNotificationsEnabled(enabled: Boolean)
    suspend fun setThemeMode(mode: AppThemeMode)
    suspend fun saveUserSession(userId: String, token: String)
    suspend fun clearUserSession()
}
