package com.example.projectpam.presentation.viewmodel

import androidx.annotation.StringRes
import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.KrsEntry
import com.example.projectpam.domain.model.UserModel

/**
 * Immutable UI State untuk lapisan Presentation ClassMU (MVVM + Clean Architecture).
 */
data class ClassMuUiState(
    val isReady: Boolean = false,
    val isOffline: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val currentUser: UserModel? = null,
    val authToken: String? = null,
    val users: List<UserModel> = emptyList(),
    val courses: List<CourseInfo> = emptyList(),
    val krsEntries: List<KrsEntry> = emptyList(),
    val broadcasts: List<BroadcastMessage> = emptyList(),
    val isRefreshing: Boolean = false,
    @param:StringRes val snackbarMessageRes: Int? = null
)
