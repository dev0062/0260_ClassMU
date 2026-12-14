package com.example.projectpam.domain.usecase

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

/**
 * Facade aggregator seluruh Domain Use Case ClassMU sesuai 4 modul SRS:
 * 1. Autentikasi & Sesi (REQ-AUTH-1..5)
 * 2. Manajemen User Admin (REQ-ADM-1..5)
 * 3. Broadcast Perkuliahan Dosen (REQ-DSN-1..5)
 * 4. Feed & Cache Offline Mahasiswa (REQ-MHS-1..5)
 */
data class ClassMuUseCases(
    // Auth & Session
    val login: LoginUseCase,
    val logout: LogoutUseCase,
    val manageOnboarding: ManageOnboardingUseCase,
    val observeSession: ObserveSessionUseCase,
    // Shared Data Observation
    val observeData: ObserveClassMuDataUseCase,
    // Admin
    val addUser: AddUserUseCase,
    val updateUser: UpdateUserUseCase,
    val toggleUserStatus: ToggleUserStatusUseCase,
    val resetUserPassword: ResetUserPasswordUseCase,
    val deleteUser: DeleteUserUseCase,
    val filterUsers: FilterUsersUseCase,
    // Dosen
    val getTaughtCourses: GetTaughtCoursesUseCase,
    val createBroadcast: CreateBroadcastUseCase,
    val updateBroadcast: UpdateBroadcastUseCase,
    val deleteBroadcast: DeleteBroadcastUseCase,
    // Mahasiswa
    val getEnrolledCourses: GetEnrolledCoursesUseCase,
    val getMahasiswaFeed: GetMahasiswaFeedUseCase,
    val filterBroadcasts: FilterBroadcastsUseCase,
    val markBroadcastRead: MarkBroadcastReadUseCase,
    val toggleReaction: ToggleBroadcastReactionUseCase,
    val refreshFeed: RefreshFeedUseCase
)
