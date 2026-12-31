package com.example.projectpam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectpam.R
import com.example.projectpam.api.UnauthorizedSseException
import com.example.projectpam.model.domain.AccountInactiveException
import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.AuthResult
import com.example.projectpam.model.domain.BroadcastActionResult
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.CsvImportResult
import com.example.projectpam.model.domain.UserDeleteResult
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.model.repository.NetworkObserver
import com.example.projectpam.model.usecase.ClassMuUseCases
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.emptyFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

/**
 * ViewModel Presentation Layer berbasis Clean Architecture & MVVM.
 * Seluruh aturan bisnis didelegasikan ke Domain UseCases (ClassMuUseCases)
 * tanpa menyentuh Room DAO, DataStore, atau Retrofit secara langsung.
 */
class ClassMuViewModel(
    private val useCases: ClassMuUseCases,
    private val networkObserver: NetworkObserver,
    private val realtimeEvents: (String) -> Flow<Unit> = { emptyFlow() }
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassMuUiState())
    val uiState: StateFlow<ClassMuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            networkObserver.isOnlineFlow.collect { isOnline ->
                _uiState.update { it.copy(isOffline = !isOnline) }
            }
        }

        viewModelScope.launch {
            combine(
                useCases.observeSession(),
                useCases.observeData.observeUsers(),
                useCases.observeData.observeCourses(),
                useCases.observeData.observeKrs(),
                useCases.observeData.observeBroadcasts()
            ) { session, users, courses, krs, broadcasts ->
                val activeUser = session.loggedInUserId?.let { id ->
                    users.firstOrNull { it.id == id && it.isActive }
                }
                _uiState.value.copy(
                    isReady = true,
                    hasCompletedOnboarding = session.hasCompletedOnboarding,
                    currentUser = activeUser,
                    authToken = session.authToken,
                    notificationsEnabled = session.notificationsEnabled,
                    themeMode = session.themeMode,
                    users = users,
                    courses = courses,
                    krsEntries = krs,
                    broadcasts = broadcasts
                )
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }

        // Langganan pembaruan real-time (SSE) & sinkronisasi ulang otomatis saat online
        viewModelScope.launch {
            _uiState
                .map { state ->
                    val canSync = !state.isOffline && state.currentUser != null && !state.authToken.isNullOrBlank()
                    if (canSync) state.authToken else null
                }
                .distinctUntilChanged()
                .collectLatest { token ->
                    if (token == null) return@collectLatest
                    while (isActive) {
                        var streamCompletedNormally = false
                        try {
                            realtimeEvents(token).collect {
                                val activeUser = _uiState.value.currentUser
                                if (activeUser != null) {
                                    useCases.refreshFeed(token, activeUser)
                                }
                            }
                            streamCompletedNormally = true
                        } catch (cancelled: CancellationException) {
                            throw cancelled
                        } catch (_: UnauthorizedSseException) {
                            val current = _uiState.value
                            _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
                            useCases.logout(current.authToken, current.courses)
                            break
                        } catch (_: AccountInactiveException) {
                            val current = _uiState.value
                            _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
                            useCases.logout(current.authToken, current.courses)
                            break
                        } catch (_: Exception) {
                            // Abaikan sementara jika SSE terputus; coba ulang di iterasi berikutnya
                        }
                        delay(if (streamCompletedNormally) 5_000L else 3_500L)
                        if (!streamCompletedNormally) {
                            val activeUser = _uiState.value.currentUser
                            if (activeUser != null) {
                                try {
                                    useCases.refreshFeed(token, activeUser)
                                } catch (_: AccountInactiveException) {
                                    val current = _uiState.value
                                    _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
                                    useCases.logout(current.authToken, current.courses)
                                    break
                                } catch (_: Exception) {
                                    // Abaikan sementara jika refresh gagal karena jaringan
                                }
                            }
                        }
                    }
                }
        }
    }

    // --- Onboarding & Autentikasi (REQ-AUTH-1..5) ---

    fun completeOnboarding() {
        viewModelScope.launch {
            useCases.manageOnboarding.complete()
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch {
            useCases.manageOnboarding.reopen()
        }
    }

    suspend fun login(identifier: String, password: String): AuthResult {
        return useCases.login(identifier, password)
    }

    fun logout() {
        val state = _uiState.value
        viewModelScope.launch {
            useCases.logout(state.authToken, state.courses)
        }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        val state = _uiState.value
        val user = state.currentUser ?: return
        viewModelScope.launch {
            useCases.updatePushNotifications(
                enabled = enabled,
                user = user,
                courses = state.courses,
                bearerToken = state.authToken
            )
            _uiState.update {
                it.copy(
                    snackbarMessageRes = if (enabled) {
                        R.string.snackbar_notifications_enabled
                    } else {
                        R.string.snackbar_notifications_disabled
                    }
                )
            }
        }
    }

    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch {
            useCases.updateThemeMode(mode)
        }
    }

    // --- Mahasiswa (REQ-MHS-1..5) ---

    fun getCoursesForCurrentMahasiswa(): List<CourseInfo> {
        val state = _uiState.value
        return useCases.getEnrolledCourses(
            currentUser = state.currentUser,
            allCourses = state.courses,
            krsEntries = state.krsEntries
        )
    }

    fun getBroadcastsForCurrentMahasiswa(): List<BroadcastMessage> {
        val state = _uiState.value
        return useCases.getMahasiswaFeed(
            currentUser = state.currentUser,
            allCourses = state.courses,
            krsEntries = state.krsEntries,
            allBroadcasts = state.broadcasts
        )
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            val state = _uiState.value
            try {
                useCases.refreshFeed(state.authToken, state.currentUser)
                delay(350)
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        snackbarMessageRes = R.string.snackbar_feed_refreshed
                    )
                }
            } catch (_: AccountInactiveException) {
                _uiState.update {
                    it.copy(
                        isRefreshing = false,
                        snackbarMessageRes = R.string.login_error_inactive
                    )
                }
                useCases.logout(state.authToken, state.courses)
            } catch (_: Exception) {
                _uiState.update { it.copy(isRefreshing = false) }
            }
        }
    }

    fun markBroadcastRead(messageId: String) {
        val state = _uiState.value
        val userId = state.currentUser?.id ?: return
        viewModelScope.launch {
            useCases.markBroadcastRead(messageId, userId, state.authToken)
        }
    }

    fun markAllBroadcastsRead() {
        val state = _uiState.value
        val userId = state.currentUser?.id ?: return
        val feed = getBroadcastsForCurrentMahasiswa()
        viewModelScope.launch {
            useCases.markBroadcastRead.markAll(userId, feed, state.authToken)
        }
    }

    fun toggleBroadcastReaction(messageId: String, emoji: String) {
        val state = _uiState.value
        val userId = state.currentUser?.id ?: return
        viewModelScope.launch {
            try {
                useCases.toggleReaction(messageId, userId, emoji, state.authToken)
            } catch (_: AccountInactiveException) {
                val current = _uiState.value
                _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
                useCases.logout(current.authToken, current.courses)
            }
        }
    }

    // --- Dosen (REQ-DSN-1..5) ---

    fun getCoursesForCurrentDosen(): List<CourseInfo> {
        val state = _uiState.value
        return useCases.getTaughtCourses(
            currentUser = state.currentUser,
            allCourses = state.courses
        )
    }

    fun createBroadcast(
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        targetKelas: String = "ALL",
        attachmentUri: String? = null,
        attachmentName: String? = null
    ) {
        val dosen = _uiState.value.currentUser ?: return
        val token = _uiState.value.authToken
        viewModelScope.launch {
            val result = useCases.createBroadcast(
                dosen = dosen,
                course = course,
                category = category,
                judul = judul,
                isi = isi,
                targetKelas = targetKelas,
                attachmentUri = attachmentUri,
                attachmentName = attachmentName,
                bearerToken = token
            )
            when (result) {
                is BroadcastActionResult.Success -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_created) }
                }
                BroadcastActionResult.AccountInactive -> {
                    val current = _uiState.value
                    _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
                    useCases.logout(current.authToken, current.courses)
                }
                BroadcastActionResult.InactiveSemesterTerm -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_inactive_semester) }
                }
                BroadcastActionResult.InvalidClass,
                BroadcastActionResult.CourseNotTaughtByDosen -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_invalid_class) }
                }
                BroadcastActionResult.Failed -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_failed) }
                }
                else -> Unit
            }
        }
    }

    fun updateBroadcast(
        messageId: String,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String,
        targetKelas: String = "",
        attachmentUri: String? = null,
        attachmentName: String? = null
    ) {
        val dosen = _uiState.value.currentUser ?: return
        val token = _uiState.value.authToken
        viewModelScope.launch {
            val result = useCases.updateBroadcast(
                dosen = dosen,
                messageId = messageId,
                course = course,
                category = category,
                judul = judul,
                isi = isi,
                targetKelas = targetKelas,
                attachmentUri = attachmentUri,
                attachmentName = attachmentName,
                bearerToken = token
            )
            when (result) {
                is BroadcastActionResult.Success -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_updated) }
                }
                BroadcastActionResult.AccountInactive -> {
                    val current = _uiState.value
                    _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
                    useCases.logout(current.authToken, current.courses)
                }
                BroadcastActionResult.InactiveSemesterTerm -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_inactive_semester) }
                }
                BroadcastActionResult.InvalidClass,
                BroadcastActionResult.CourseNotTaughtByDosen -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_invalid_class) }
                }
                BroadcastActionResult.Failed -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_failed) }
                }
                else -> Unit
            }
        }
    }

    fun deleteBroadcast(messageId: String) {
        val dosen = _uiState.value.currentUser ?: return
        val token = _uiState.value.authToken
        viewModelScope.launch {
            when (useCases.deleteBroadcast(dosen, messageId, token)) {
                is BroadcastActionResult.Success -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_deleted) }
                }
                BroadcastActionResult.AccountInactive -> {
                    val current = _uiState.value
                    _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
                    useCases.logout(current.authToken, current.courses)
                }
                BroadcastActionResult.Failed -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_delete_failed) }
                }
                else -> Unit
            }
        }
    }

    // --- Admin (REQ-ADM-1..5) ---

    suspend fun addUser(
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        kodeMk: String? = null,
        namaMk: String? = null,
        semester: String? = null,
        kelas: String? = null,
        courseAssignments: List<CourseAssignmentInput> = emptyList()
    ): UserSaveResult {
        val token = _uiState.value.authToken
        val result = useCases.addUser(
            nama = nama,
            nomorInduk = nomorInduk,
            email = email,
            password = password,
            role = role,
            prodi = prodi,
            isActive = isActive,
            bearerToken = token,
            kodeMk = kodeMk,
            namaMk = namaMk,
            semester = semester,
            kelas = kelas,
            courseAssignments = courseAssignments
        )
        if (result is UserSaveResult.Success) {
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_added) }
        }
        return result
    }

    suspend fun updateUser(
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        courseAssignments: List<CourseAssignmentInput>? = null
    ): UserSaveResult {
        val token = _uiState.value.authToken
        val result = useCases.updateUser(
            userId = userId,
            nama = nama,
            nomorInduk = nomorInduk,
            email = email,
            role = role,
            prodi = prodi,
            isActive = isActive,
            bearerToken = token,
            courseAssignments = courseAssignments
        )
        if (result is UserSaveResult.Success) {
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_updated) }
        }
        return result
    }

    suspend fun importUsersCsv(
        csvText: String,
        defaultRole: UserRole?
    ): CsvImportResult? {
        val token = _uiState.value.authToken
        return try {
            useCases.addUser.importCsv(
                csvText = csvText,
                defaultRole = defaultRole,
                bearerToken = token
            )
        } catch (_: AccountInactiveException) {
            val current = _uiState.value
            _uiState.update { it.copy(snackbarMessageRes = R.string.login_error_inactive) }
            useCases.logout(current.authToken, current.courses)
            null
        }
    }

    fun toggleUserActive(userId: String) {
        val state = _uiState.value
        val actor = state.currentUser ?: return
        viewModelScope.launch {
            if (useCases.toggleUserStatus(actor, userId, state.authToken) != null) {
                _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_status_changed) }
            }
        }
    }

    fun resetUserPassword(userId: String, newPassword: String) {
        val state = _uiState.value
        val actor = state.currentUser ?: return
        viewModelScope.launch {
            if (useCases.resetUserPassword(actor, userId, newPassword, state.authToken)) {
                _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_password_reset) }
            }
        }
    }

    fun deleteUser(userId: String) {
        val state = _uiState.value
        val actor = state.currentUser ?: return
        viewModelScope.launch {
            when (useCases.deleteUser(actor, userId, state.authToken)) {
                UserDeleteResult.CannotDeleteSelf -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_cannot_delete_self) }
                }
                UserDeleteResult.CannotDeleteMahasiswa -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_cannot_delete_mahasiswa) }
                }
                UserDeleteResult.HasRelatedData -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_cannot_delete_related) }
                }
                UserDeleteResult.Failed -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_delete_failed) }
                }
                UserDeleteResult.Success -> {
                    _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_deleted) }
                }
                UserDeleteResult.Unauthorized -> Unit
            }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessageRes = null) }
    }
}
