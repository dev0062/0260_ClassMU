package com.example.projectpam.domain.repository

import kotlinx.coroutines.flow.Flow

/**
 * Kontrak observasi status konektivitas jaringan (SRS 5.4 Reliability - status offline).
 */
interface NetworkObserver {
    val isOnlineFlow: Flow<Boolean>
}
