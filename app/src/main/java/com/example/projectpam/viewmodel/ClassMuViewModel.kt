package com.example.projectpam.viewmodel

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.projectpam.R
import com.example.projectpam.data.local.SessionManager
import com.example.projectpam.data.model.BroadcastCategory
import com.example.projectpam.data.model.BroadcastMessage
import com.example.projectpam.data.model.CourseInfo
import com.example.projectpam.data.model.KrsEntry
import com.example.projectpam.data.model.UserModel
import com.example.projectpam.data.model.UserRole
import com.example.projectpam.data.repository.AuthResult
import com.example.projectpam.data.repository.ClassMuRepository
import com.example.projectpam.data.repository.UserSaveResult
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ClassMuUiState(
    val isReady: Boolean = false,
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

class ClassMuViewModel(
    private val repository: ClassMuRepository,
    private val sessionManager: SessionManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ClassMuUiState())
    val uiState: StateFlow<ClassMuUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureSeedDataIfEmpty()

            combine(
                sessionManager.sessionFlow,
                repository.observeUsers(),
                repository.observeCourses(),
                repository.observeKrs(),
                repository.observeBroadcasts()
            ) { session, users, courses, krs, broadcasts ->
                val activeUser = session.loggedInUserId?.let { id ->
                    users.firstOrNull { it.id == id && it.isActive }
                }
                _uiState.value.copy(
                    isReady = true,
                    hasCompletedOnboarding = session.hasCompletedOnboarding,
                    currentUser = activeUser,
                    authToken = session.authToken,
                    users = users,
                    courses = courses,
                    krsEntries = krs,
                    broadcasts = broadcasts
                )
            }.collect { nextState ->
                _uiState.value = nextState
            }
        }
    }

    fun completeOnboarding() {
        viewModelScope.launch {
            sessionManager.setOnboardingCompleted(true)
        }
    }

    fun reopenOnboarding() {
        viewModelScope.launch {
            sessionManager.setOnboardingCompleted(false)
        }
    }

    suspend fun login(identifier: String, password: String): AuthResult {
        val result = repository.authenticate(identifier, password)
        if (result is AuthResult.Success) {
            sessionManager.saveUserSession(userId = result.user.id, token = result.token)
        }
        return result
    }

    fun logout() {
        viewModelScope.launch {
            sessionManager.clearUserSession()
        }
    }

    fun getCoursesForCurrentMahasiswa(): List<CourseInfo> {
        val state = _uiState.value
        val user = state.currentUser ?: return emptyList()
        val takenIds = state.krsEntries
            .filter { it.idMahasiswa == user.id }
            .map { it.idMk }
            .toSet()
        return state.courses.filter { it.idMk in takenIds }
    }

    fun getCoursesForCurrentDosen(): List<CourseInfo> {
        val state = _uiState.value
        val user = state.currentUser ?: return emptyList()
        return state.courses.filter { it.idDosen == user.id }
    }

    fun getBroadcastsForCurrentMahasiswa(): List<BroadcastMessage> {
        val takenIds = getCoursesForCurrentMahasiswa().map { it.idMk }.toSet()
        return _uiState.value.broadcasts.filter { it.idMk in takenIds }
    }

    fun refreshFeed() {
        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true) }
            repository.syncFromServerIfAvailable(_uiState.value.authToken)
            delay(350)
            _uiState.update {
                it.copy(
                    isRefreshing = false,
                    snackbarMessageRes = R.string.snackbar_feed_refreshed
                )
            }
        }
    }

    fun markBroadcastRead(messageId: String) {
        val userId = _uiState.value.currentUser?.id ?: return
        viewModelScope.launch {
            repository.markBroadcastRead(messageId, userId)
        }
    }

    fun markAllBroadcastsRead() {
        val userId = _uiState.value.currentUser?.id ?: return
        val unreadIds = getBroadcastsForCurrentMahasiswa()
            .filter { !it.isReadBy(userId) }
            .map { it.id }
        viewModelScope.launch {
            unreadIds.forEach { id ->
                repository.markBroadcastRead(id, userId)
            }
        }
    }

    fun createBroadcast(
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String
    ) {
        val dosen = _uiState.value.currentUser ?: return
        if (dosen.role != UserRole.DOSEN) return
        val token = _uiState.value.authToken
        viewModelScope.launch {
            repository.createBroadcast(dosen, course, category, judul, isi, token)
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_created) }
        }
    }

    fun updateBroadcast(
        messageId: String,
        course: CourseInfo,
        category: BroadcastCategory,
        judul: String,
        isi: String
    ) {
        val dosen = _uiState.value.currentUser ?: return
        if (dosen.role != UserRole.DOSEN) return
        val token = _uiState.value.authToken
        viewModelScope.launch {
            repository.updateBroadcast(messageId, course, category, judul, isi, token)
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_updated) }
        }
    }

    fun deleteBroadcast(messageId: String) {
        val dosen = _uiState.value.currentUser ?: return
        if (dosen.role != UserRole.DOSEN) return
        val token = _uiState.value.authToken
        viewModelScope.launch {
            repository.deleteBroadcast(messageId, token)
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_broadcast_deleted) }
        }
    }

    suspend fun addUser(
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean
    ): UserSaveResult {
        val result = repository.addUser(nama, nomorInduk, email, password, role, prodi, isActive)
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
        isActive: Boolean
    ): UserSaveResult {
        val result = repository.updateUser(userId, nama, nomorInduk, email, role, prodi, isActive)
        if (result is UserSaveResult.Success) {
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_updated) }
        }
        return result
    }

    fun toggleUserActive(userId: String) {
        if (_uiState.value.currentUser?.id == userId) return
        viewModelScope.launch {
            repository.toggleUserActive(userId)
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_status_changed) }
        }
    }

    fun resetUserPassword(userId: String, newPassword: String) {
        viewModelScope.launch {
            if (repository.resetUserPassword(userId, newPassword)) {
                _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_password_reset) }
            }
        }
    }

    fun deleteUser(userId: String) {
        if (_uiState.value.currentUser?.id == userId) {
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_cannot_delete_self) }
            return
        }
        viewModelScope.launch {
            repository.deleteUser(userId)
            _uiState.update { it.copy(snackbarMessageRes = R.string.snackbar_user_deleted) }
        }
    }

    fun clearSnackbar() {
        _uiState.update { it.copy(snackbarMessageRes = null) }
    }
}
