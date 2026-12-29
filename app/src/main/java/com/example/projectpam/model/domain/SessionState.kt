package com.example.projectpam.model.domain

/**
 * Preferensi mode tampilan aplikasi ClassMU yang dapat dipilih langsung oleh pengguna.
 */
enum class AppThemeMode(val storageKey: String) {
    SYSTEM("system"),
    LIGHT("light"),
    DARK("dark");

    companion object {
        fun fromKey(raw: String?): AppThemeMode =
            entries.firstOrNull { it.storageKey.equals(raw, ignoreCase = true) } ?: SYSTEM
    }
}

/**
 * State sesi pengguna, preferensi tema, dan status In-App Onboarding (SRS 2.6 & REQ-AUTH-3/5).
 */
data class SessionState(
    val hasCompletedOnboarding: Boolean = false,
    val loggedInUserId: String? = null,
    val authToken: String? = null,
    val notificationsEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM
)
