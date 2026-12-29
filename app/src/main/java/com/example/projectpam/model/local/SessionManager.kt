package com.example.projectpam.model.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.SessionState
import com.example.projectpam.model.local.security.SessionCryptoHelper
import com.example.projectpam.model.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.classMuDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "classmu_session_prefs"
)

/**
 * Implementasi SessionRepository berbasis DataStore Preferences terenkripsi (SRS 2.4 & 5.3).
 * Token autentikasi dienkripsi dengan Android Keystore AES-256-GCM sebelum disimpan.
 */
class SessionManager(
    private val context: Context,
    private val cryptoHelper: SessionCryptoHelper = SessionCryptoHelper()
) : SessionRepository {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val THEME_MODE = stringPreferencesKey("theme_mode")
    }

    override val sessionFlow: Flow<SessionState> = context.classMuDataStore.data.map { prefs ->
        val rawToken = prefs[Keys.AUTH_TOKEN]
        val decryptedToken = rawToken?.let { cryptoHelper.decrypt(it) }?.ifBlank { null }
        SessionState(
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID],
            authToken = decryptedToken,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            themeMode = AppThemeMode.fromKey(prefs[Keys.THEME_MODE])
        )
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = completed
        }
    }

    override suspend fun setNotificationsEnabled(enabled: Boolean) {
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
        }
    }

    override suspend fun setThemeMode(mode: AppThemeMode) {
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.storageKey
        }
    }

    override suspend fun saveUserSession(userId: String, token: String) {
        val encryptedToken = cryptoHelper.encrypt(token)
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN_USER_ID] = userId
            if (encryptedToken.isNotBlank()) {
                prefs[Keys.AUTH_TOKEN] = encryptedToken
            } else {
                prefs.remove(Keys.AUTH_TOKEN)
            }
        }
    }

    override suspend fun clearUserSession() {
        context.classMuDataStore.edit { prefs ->
            prefs.remove(Keys.LOGGED_IN_USER_ID)
            prefs.remove(Keys.AUTH_TOKEN)
        }
    }
}
