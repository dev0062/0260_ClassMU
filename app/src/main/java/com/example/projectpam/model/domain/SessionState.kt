package com.example.projectpam.model.domain

/**
 * State sesi pengguna dan status In-App Onboarding (SRS 2.6 & REQ-AUTH-3/5).
 */
data class SessionState(
    val hasCompletedOnboarding: Boolean = false,
    val loggedInUserId: String? = null,
    val authToken: String? = null,
    val notificationsEnabled: Boolean = true
)
