package com.example.projectpam.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.classMuDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "classmu_session_prefs"
)

data class SessionState(
    val hasCompletedOnboarding: Boolean = false,
    val loggedInUserId: String? = null,
    val authToken: String? = null
)

/**
 * Manajemen sesi lokal berbasis DataStore Preferences (sesuai SRS 2.4 & REQ-AUTH-3/5).
 */
class SessionManager(private val context: Context) {

    private object Keys {
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val LOGGED_IN_USER_ID = stringPreferencesKey("logged_in_user_id")
        val AUTH_TOKEN = stringPreferencesKey("auth_token")
    }

    val sessionFlow: Flow<SessionState> = context.classMuDataStore.data.map { prefs ->
        SessionState(
            hasCompletedOnboarding = prefs[Keys.ONBOARDING_DONE] ?: false,
            loggedInUserId = prefs[Keys.LOGGED_IN_USER_ID],
            authToken = prefs[Keys.AUTH_TOKEN]
        )
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.ONBOARDING_DONE] = completed
        }
    }

    suspend fun saveUserSession(userId: String, token: String) {
        context.classMuDataStore.edit { prefs ->
            prefs[Keys.LOGGED_IN_USER_ID] = userId
            prefs[Keys.AUTH_TOKEN] = token
        }
    }

    suspend fun clearUserSession() {
        context.classMuDataStore.edit { prefs ->
            prefs.remove(Keys.LOGGED_IN_USER_ID)
            prefs.remove(Keys.AUTH_TOKEN)
        }
    }
}
