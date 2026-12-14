package com.example.projectpam.di

import android.content.Context
import com.example.projectpam.BuildConfig
import com.example.projectpam.data.local.NetworkMonitor
import com.example.projectpam.data.local.SessionManager
import com.example.projectpam.data.local.room.DatabaseClassMu
import com.example.projectpam.data.local.security.SessionCryptoHelper
import com.example.projectpam.data.remote.ServiceApiClassMu
import com.example.projectpam.data.repository.OfflineFirstClassMuRepository
import com.example.projectpam.domain.repository.ClassMuRepository
import com.example.projectpam.domain.repository.NetworkObserver
import com.example.projectpam.domain.repository.SessionRepository
import com.example.projectpam.domain.usecase.ClassMuUseCases
import com.example.projectpam.domain.usecase.admin.AddUserUseCase
import com.example.projectpam.domain.usecase.admin.DeleteUserUseCase
import com.example.projectpam.domain.usecase.admin.FilterUsersUseCase
import com.example.projectpam.domain.usecase.admin.ResetUserPasswordUseCase
import com.example.projectpam.domain.usecase.admin.ToggleUserStatusUseCase
import com.example.projectpam.domain.usecase.admin.UpdateUserUseCase
import com.example.projectpam.domain.usecase.auth.LoginUseCase
import com.example.projectpam.domain.usecase.auth.LogoutUseCase
import com.example.projectpam.domain.usecase.auth.ManageOnboardingUseCase
import com.example.projectpam.domain.usecase.auth.ObserveSessionUseCase
import com.example.projectpam.domain.usecase.dosen.CreateBroadcastUseCase
import com.example.projectpam.domain.usecase.dosen.DeleteBroadcastUseCase
import com.example.projectpam.domain.usecase.dosen.GetTaughtCoursesUseCase
import com.example.projectpam.domain.usecase.dosen.UpdateBroadcastUseCase
import com.example.projectpam.domain.usecase.mahasiswa.FilterBroadcastsUseCase
import com.example.projectpam.domain.usecase.mahasiswa.GetEnrolledCoursesUseCase
import com.example.projectpam.domain.usecase.mahasiswa.GetMahasiswaFeedUseCase
import com.example.projectpam.domain.usecase.mahasiswa.MarkBroadcastReadUseCase
import com.example.projectpam.domain.usecase.mahasiswa.ObserveClassMuDataUseCase
import com.example.projectpam.domain.usecase.mahasiswa.RefreshFeedUseCase
import com.example.projectpam.domain.usecase.mahasiswa.ToggleBroadcastReactionUseCase
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit

/**
 * Clean Architecture Dependency Container (Manual DI Container ClassMU).
 * Merakit Data Layer (Room, DataStore, Retrofit) -> Domain Layer (Repository & UseCases) -> Presentation Layer.
 */
interface AppContainer {
    val classMuRepository: ClassMuRepository
    val sessionRepository: SessionRepository
    val networkObserver: NetworkObserver
    val useCases: ClassMuUseCases
}

class DefaultAppContainer(private val context: Context) : AppContainer {

    // Base URL dibaca dari konfigurasi BuildConfig (gradle.properties: CLASSMU_API_BASE_URL)
    private val baseUrl = BuildConfig.API_BASE_URL

    private val loggingInterceptor = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BASIC
    }

    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            .addInterceptor(loggingInterceptor)
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(4, TimeUnit.SECONDS)
            .writeTimeout(4, TimeUnit.SECONDS)
            .build()
    }

    private val jsonConfig = Json {
        ignoreUnknownKeys = true
        prettyPrint = true
        isLenient = true
    }

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(baseUrl)
            .addConverterFactory(jsonConfig.asConverterFactory("application/json".toMediaType()))
            .client(okHttpClient)
            .build()
    }

    private val apiService: ServiceApiClassMu by lazy {
        retrofit.create(ServiceApiClassMu::class.java)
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
