package com.example.projectpam.viewmodel

import androidx.annotation.StringRes
import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel

/**
 * Immutable UI State untuk lapisan Presentation ClassMU (MVVM + Clean Architecture).
 */
data class ClassMuUiState(
    val isReady: Boolean = false,
    val isOffline: Boolean = false,
    val hasCompletedOnboarding: Boolean = false,
    val currentUser: UserModel? = null,
    val authToken: String? = null,
    val notificationsEnabled: Boolean = true,
    val themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    val users: List<UserModel> = emptyList(),
    val courses: List<CourseInfo> = emptyList(),
    val krsEntries: List<KrsEntry> = emptyList(),
    val broadcasts: List<BroadcastMessage> = emptyList(),
    val isRefreshing: Boolean = false,
    @param:StringRes val snackbarMessageRes: Int? = null
)
