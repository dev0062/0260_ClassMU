package com.example.projectpam.utils.di

import android.content.Context
import com.example.projectpam.api.RetrofitApiClient
import com.example.projectpam.api.service.ServiceApiClassMu
import com.example.projectpam.model.local.NetworkMonitor
import com.example.projectpam.model.local.SessionManager
import com.example.projectpam.model.local.room.DatabaseClassMu
import com.example.projectpam.model.local.security.SessionCryptoHelper
import com.example.projectpam.model.repository.OfflineFirstClassMuRepository
import com.example.projectpam.model.repository.ClassMuRepository
import com.example.projectpam.model.repository.NetworkObserver
import com.example.projectpam.model.repository.SessionRepository
import com.example.projectpam.model.usecase.ClassMuUseCases
import com.example.projectpam.model.usecase.admin.AddUserUseCase
import com.example.projectpam.model.usecase.admin.DeleteUserUseCase
import com.example.projectpam.model.usecase.admin.FilterUsersUseCase
import com.example.projectpam.model.usecase.admin.ResetUserPasswordUseCase
import com.example.projectpam.model.usecase.admin.ToggleUserStatusUseCase
import com.example.projectpam.model.usecase.admin.UpdateUserUseCase
import com.example.projectpam.model.usecase.auth.LoginUseCase
import com.example.projectpam.model.usecase.auth.LogoutUseCase
import com.example.projectpam.model.usecase.auth.ManageOnboardingUseCase
import com.example.projectpam.model.usecase.auth.ObserveSessionUseCase
import com.example.projectpam.model.usecase.dosen.CreateBroadcastUseCase
import com.example.projectpam.model.usecase.dosen.DeleteBroadcastUseCase
import com.example.projectpam.model.usecase.dosen.GetTaughtCoursesUseCase
import com.example.projectpam.model.usecase.dosen.UpdateBroadcastUseCase
import com.example.projectpam.model.usecase.mahasiswa.FilterBroadcastsUseCase
import com.example.projectpam.model.usecase.mahasiswa.GetEnrolledCoursesUseCase
import com.example.projectpam.model.usecase.mahasiswa.GetMahasiswaFeedUseCase
import com.example.projectpam.model.usecase.mahasiswa.MarkBroadcastReadUseCase
import com.example.projectpam.model.usecase.mahasiswa.ObserveClassMuDataUseCase
import com.example.projectpam.model.usecase.mahasiswa.RefreshFeedUseCase
import com.example.projectpam.model.usecase.mahasiswa.ToggleBroadcastReactionUseCase

/**
 * Clean Architecture Dependency Container (Manual DI Container ClassMU).
 * Merakit paket `api`, `model`, dan `viewmodel` sesuai prinsip Dependency Inversion.
 */
interface AppContainer {
    val classMuRepository: ClassMuRepository
    val sessionRepository: SessionRepository
    val networkObserver: NetworkObserver
    val useCases: ClassMuUseCases
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    private val apiService: ServiceApiClassMu by lazy {
        RetrofitApiClient.createService()
    }

    private val database: DatabaseClassMu by lazy {
        DatabaseClassMu.getDatabase(context)
    }

    private val sessionCryptoHelper: SessionCryptoHelper by lazy {
        SessionCryptoHelper()
    }

    override val sessionRepository: SessionRepository by lazy {
        SessionManager(context, sessionCryptoHelper)
    }

    override val networkObserver: NetworkObserver by lazy {
        NetworkMonitor(context)
    }

    override val classMuRepository: ClassMuRepository by lazy {
        OfflineFirstClassMuRepository(
            dao = database.classMuDao(),
            apiService = apiService
        )
    }

    override val useCases: ClassMuUseCases by lazy {
        val getEnrolledCourses = GetEnrolledCoursesUseCase()
        ClassMuUseCases(
            // Auth & Session (REQ-AUTH-1..5)
            login = LoginUseCase(classMuRepository, sessionRepository),
            logout = LogoutUseCase(sessionRepository),
            manageOnboarding = ManageOnboardingUseCase(sessionRepository),
            observeSession = ObserveSessionUseCase(sessionRepository),
            // Shared Reactive Data
            observeData = ObserveClassMuDataUseCase(classMuRepository),
            // Admin (REQ-ADM-1..5)
            addUser = AddUserUseCase(classMuRepository),
            updateUser = UpdateUserUseCase(classMuRepository),
            toggleUserStatus = ToggleUserStatusUseCase(classMuRepository),
            resetUserPassword = ResetUserPasswordUseCase(classMuRepository),
            deleteUser = DeleteUserUseCase(classMuRepository),
            filterUsers = FilterUsersUseCase(),
            // Dosen (REQ-DSN-1..5)
            getTaughtCourses = GetTaughtCoursesUseCase(),
            createBroadcast = CreateBroadcastUseCase(classMuRepository),
            updateBroadcast = UpdateBroadcastUseCase(classMuRepository),
            deleteBroadcast = DeleteBroadcastUseCase(classMuRepository),
            // Mahasiswa (REQ-MHS-1..5)
            getEnrolledCourses = getEnrolledCourses,
            getMahasiswaFeed = GetMahasiswaFeedUseCase(getEnrolledCourses),
            filterBroadcasts = FilterBroadcastsUseCase(),
            markBroadcastRead = MarkBroadcastReadUseCase(classMuRepository),
            toggleReaction = ToggleBroadcastReactionUseCase(classMuRepository),
            refreshFeed = RefreshFeedUseCase(classMuRepository)
        )
    }
}
