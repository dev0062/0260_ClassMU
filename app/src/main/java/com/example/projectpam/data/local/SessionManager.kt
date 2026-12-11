package com.example.projectpam.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.projectpam.domain.model.SessionState
import com.example.projectpam.domain.repository.SessionRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.classMuDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "classmu_session_prefs"
)

/**
 * Implementasi SessionRepository berbasis DataStore Preferences (sesuai SRS 2.4 & REQ-AUTH-3/5).
 */
class SessionManager(private val context: Context) : SessionRepository {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
    }

    override val sessionFlow: Flow<SessionState> = context.classMuDataStore.data.map { prefs ->
        SessionState(
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID],
            authToken = prefs[Keys.AUTH_TOKEN]
        )
    }

    override suspend fun setOnboardingCompleted(completed: Boolean) {
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = completed
        }
    }

    override suspend fun saveUserSession(userId: String, token: String) {
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN_USER_ID] = userId
            prefs[Keys.AUTH_TOKEN] = token
        }
    }

    override suspend fun clearUserSession() {
        context.classMuDataStore.edit { prefs ->
            prefs.remove(Keys.LOGGED_IN_USER_ID)
            prefs.remove(Keys.AUTH_TOKEN)
        }
    }
}
