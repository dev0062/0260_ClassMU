package com.example.projectpam.ui.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.animation.Crossfade
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource
import com.example.projectpam.R
import com.example.projectpam.data.local.DummyData
import com.example.projectpam.data.model.BroadcastMessage
import com.example.projectpam.data.model.UserModel
import com.example.projectpam.data.model.UserRole
import com.example.projectpam.ui.screen.admin.AdminHomeScreen
import com.example.projectpam.ui.screen.auth.LoginScreen
import com.example.projectpam.ui.screen.dosen.CreateBroadcastScreen
import com.example.projectpam.ui.screen.dosen.DosenHomeScreen
import com.example.projectpam.ui.screen.mahasiswa.BroadcastDetailScreen
import com.example.projectpam.ui.screen.mahasiswa.MahasiswaHomeScreen
import java.util.UUID

private sealed interface AppRoute {
    data object Login : AppRoute
    data object MahasiswaHome : AppRoute
    data object DosenHome : AppRoute
    data object CreateBroadcast : AppRoute
    data object AdminHome : AppRoute
    data class BroadcastDetail(val messageId: String, val returnTo: AppRoute) : AppRoute
}

@Composable
fun ClassMuApp() {
    val users = remember { mutableStateListOf(*DummyData.initialUsers.toTypedArray()) }
    val broadcasts = remember { mutableStateListOf(*DummyData.initialBroadcasts.toTypedArray()) }
    val courses = remember { DummyData.initialCourses }
    val justNowLabel = stringResource(R.string.time_just_now)

    var currentUser by remember { mutableStateOf<UserModel?>(null) }
    var currentRoute by remember { mutableStateOf<AppRoute>(AppRoute.Login) }

    fun navigateForUser(user: UserModel) {
        currentUser = user
        currentRoute = when (user.role) {
            UserRole.MAHASISWA -> AppRoute.MahasiswaHome
            UserRole.DOSEN -> AppRoute.DosenHome
            UserRole.ADMIN -> AppRoute.AdminHome
        }
    }

    fun logout() {
        currentUser = null
        currentRoute = AppRoute.Login
    }

    when (val route = currentRoute) {
        is AppRoute.BroadcastDetail -> {
            BackHandler { currentRoute = route.returnTo }
        }
        AppRoute.CreateBroadcast -> {
            BackHandler { currentRoute = AppRoute.DosenHome }
        }
        else -> Unit
    }

    Crossfade(targetState = currentRoute, label = "ClassMuRoute") { route ->
        when (route) {
            AppRoute.Login -> {
                LoginScreen(
                    onLoginWithRole = { role ->
                        val matched = users.firstOrNull { it.role == role && it.isActive }
                            ?: users.firstOrNull { it.role == role }
                        if (matched != null) {
                            navigateForUser(matched)
                        }
                    },
                    onLoginWithIdentifier = { input ->
                        val matched = users.firstOrNull {
                            it.isActive && (
                                it.nomorInduk.equals(input, ignoreCase = true) ||
                                    it.email.equals(input, ignoreCase = true) ||
                                    it.nama.equals(input, ignoreCase = true)
                                )
                        }
                        if (matched != null) {
                            navigateForUser(matched)
                            true
                        } else {
                            false
                        }
                    }
                )
            }

            AppRoute.MahasiswaHome -> {
                val user = currentUser ?: users.first { it.role == UserRole.MAHASISWA }
                MahasiswaHomeScreen(
                    currentUser = user,
                    broadcasts = broadcasts,
                    courses = courses,
                    onBroadcastClick = { message ->
                        val idx = broadcasts.indexOfFirst { it.id == message.id }
                        if (idx != -1 && !broadcasts[idx].isRead) {
                            broadcasts[idx] = broadcasts[idx].copy(isRead = true)
                        }
                        currentRoute = AppRoute.BroadcastDetail(
                            messageId = message.id,
                            returnTo = AppRoute.MahasiswaHome
                        )
                    },
                    onMarkAllRead = {
                        for (i in broadcasts.indices) {
                            if (!broadcasts[i].isRead) {
                                broadcasts[i] = broadcasts[i].copy(isRead = true)
                            }
                        }
                    },
                    onLogout = ::logout
                )
            }

            AppRoute.DosenHome -> {
                val user = currentUser ?: users.first { it.role == UserRole.DOSEN }
                val taughtCourses = courses.filter { it.namaDosen == user.nama }
                    .ifEmpty { courses.take(2) }
                DosenHomeScreen(
                    currentUser = user,
                    taughtCourses = taughtCourses,
                    broadcasts = broadcasts,
                    onBroadcastClick = { message ->
                        currentRoute = AppRoute.BroadcastDetail(
                            messageId = message.id,
                            returnTo = AppRoute.DosenHome
                        )
                    },
                    onCreateBroadcastClick = {
                        currentRoute = AppRoute.CreateBroadcast
                    },
                    onTogglePin = { messageId ->
                        val idx = broadcasts.indexOfFirst { it.id == messageId }
                        if (idx != -1) {
                            broadcasts[idx] = broadcasts[idx].copy(isPinned = !broadcasts[idx].isPinned)
                        }
                    },
                    onDeleteBroadcast = { messageId ->
                        broadcasts.removeAll { it.id == messageId }
                    },
                    onLogout = ::logout
                )
            }

            AppRoute.CreateBroadcast -> {
                val user = currentUser ?: users.first { it.role == UserRole.DOSEN }
                val taughtCourses = courses.filter { it.namaDosen == user.nama }
                    .ifEmpty { courses.take(2) }
                CreateBroadcastScreen(
                    taughtCourses = taughtCourses,
                    onBack = { currentRoute = AppRoute.DosenHome },
                    onSubmit = { course, category, judul, isi, infoTambahan, isPinned ->
                        broadcasts.add(
                            index = 0,
                            element = BroadcastMessage(
                                id = "bc-${UUID.randomUUID().toString().take(6)}",
                                judul = judul,
                                isi = isi,
                                kodeMatkul = course.kode,
                                namaMatkul = course.nama,
                                kelas = course.kelas,
                                namaDosen = user.nama,
                                dosenId = user.id,
                                waktuKirim = justNowLabel,
                                kategori = category,
                                infoTambahan = infoTambahan,
                                isPinned = isPinned,
                                isRead = false
                            )
                        )
                        currentRoute = AppRoute.DosenHome
                    }
                )
            }

            AppRoute.AdminHome -> {
                val user = currentUser ?: users.first { it.role == UserRole.ADMIN }
                AdminHomeScreen(
                    currentUser = user,
                    users = users,
                    onAddUser = { newUser ->
                        users.add(0, newUser)
                    },
                    onUpdateUser = { updated ->
                        val idx = users.indexOfFirst { it.id == updated.id }
                        if (idx != -1) {
                            users[idx] = updated
                            if (currentUser?.id == updated.id) {
                                currentUser = updated
                            }
                        }
                    },
                    onToggleUserActive = { userId ->
                        val idx = users.indexOfFirst { it.id == userId }
                        if (idx != -1) {
                            users[idx] = users[idx].copy(isActive = !users[idx].isActive)
                        }
                    },
                    onDeleteUser = { userId ->
                        users.removeAll { it.id == userId }
                    },
                    onLogout = ::logout
                )
            }

            is AppRoute.BroadcastDetail -> {
                val message = broadcasts.firstOrNull { it.id == route.messageId }
                if (message != null) {
                    BroadcastDetailScreen(
                        message = message,
                        onBack = { currentRoute = route.returnTo }
                    )
                } else {
                    currentRoute = route.returnTo
                }
            }
        }
    }
}
