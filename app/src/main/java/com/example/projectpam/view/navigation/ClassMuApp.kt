package com.example.projectpam.view.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.projectpam.model.domain.AuthResult
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.viewmodel.ClassMuViewModel
import com.example.projectpam.viewmodel.PenyediaViewModel
import com.example.projectpam.view.components.EmptyStateView
import com.example.projectpam.view.screen.admin.AdminHomeScreen
import com.example.projectpam.view.screen.auth.LoginScreen
import com.example.projectpam.view.screen.dosen.CreateBroadcastScreen
import com.example.projectpam.view.screen.dosen.DosenHomeScreen
import com.example.projectpam.view.screen.mahasiswa.BroadcastDetailScreen
import com.example.projectpam.view.screen.mahasiswa.MahasiswaHomeScreen
import com.example.projectpam.view.screen.onboarding.OnboardingScreen
import com.example.projectpam.view.screen.splash.ClassMuSplashOverlay
import com.example.projectpam.view.theme.ProjectPAMTheme

/**
 * Entry Navigasi utama ClassMU (selaras pola PetaNavigasi / HostNavigasi Praktikum 8 & 10).
 */
@Composable
fun ClassMuApp(
    navController: NavHostController = rememberNavController(),
    viewModel: ClassMuViewModel = viewModel(factory = PenyediaViewModel.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }
    val context = LocalContext.current

    LaunchedEffect(uiState.snackbarMessageRes) {
        val messageRes = uiState.snackbarMessageRes
        if (messageRes != null) {
            snackbarHostState.showSnackbar(context.getString(messageRes))
            viewModel.clearSnackbar()
        }
    }

    ProjectPAMTheme(
        activeRole = uiState.currentUser?.role,
        themeMode = uiState.themeMode
    ) {
        var showSplash by rememberSaveable { mutableStateOf(true) }

        Box(modifier = Modifier.fillMaxSize()) {
            if (uiState.isReady) {
                val startDestination = remember(uiState.isReady) {
                    when {
                        !uiState.hasCompletedOnboarding -> DestinasiOnboarding.route
                        uiState.currentUser == null -> DestinasiLogin.route
                        else -> routeForRole(uiState.currentUser!!.role)
                    }
                }

                HostNavigasi(
                    navController = navController,
                    startDestination = startDestination,
                    viewModel = viewModel,
                    snackbarHostState = snackbarHostState
                )
            }

            AnimatedVisibility(
                visible = showSplash || !uiState.isReady,
                enter = fadeIn(tween(120)),
                exit = fadeOut(tween(300, easing = FastOutSlowInEasing)) +
                    scaleOut(targetScale = 1.05f, animationSpec = tween(300, easing = FastOutSlowInEasing))
            ) {
                ClassMuSplashOverlay(
                    isAppReady = uiState.isReady,
                    onAnimationFinished = { showSplash = false }
                )
            }
        }
    }
}

private fun routeForRole(role: UserRole): String = when (role) {
    UserRole.MAHASISWA -> DestinasiMahasiswa.route
    UserRole.DOSEN -> DestinasiDosen.route
    UserRole.ADMIN -> DestinasiAdmin.route
}

@Composable
fun HostNavigasi(
    navController: NavHostController,
    startDestination: String,
    viewModel: ClassMuViewModel,
    snackbarHostState: SnackbarHostState,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsState()

    fun navigateRoot(route: String) {
        navController.navigate(route) {
            popUpTo(0) { inclusive = true }
            launchSingleTop = true
        }
    }

    LaunchedEffect(uiState.isReady, uiState.hasCompletedOnboarding, uiState.currentUser?.id) {
        if (uiState.isReady && uiState.hasCompletedOnboarding && uiState.currentUser == null) {
            val currentRoute = navController.currentBackStackEntry?.destination?.route
            if (currentRoute != DestinasiLogin.route && currentRoute != DestinasiOnboarding.route) {
                navigateRoot(DestinasiLogin.route)
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination,
        modifier = modifier,
        enterTransition = {
            fadeIn(animationSpec = tween(250, easing = FastOutSlowInEasing)) +
                slideInHorizontally(animationSpec = tween(280, easing = FastOutSlowInEasing)) { it / 5 }
        },
        exitTransition = {
            fadeOut(animationSpec = tween(190, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(animationSpec = tween(240, easing = FastOutSlowInEasing)) { -it / 9 }
        },
        popEnterTransition = {
            fadeIn(animationSpec = tween(230, easing = FastOutSlowInEasing)) +
                slideInHorizontally(animationSpec = tween(260, easing = FastOutSlowInEasing)) { -it / 9 }
        },
        popExitTransition = {
            fadeOut(animationSpec = tween(190, easing = FastOutSlowInEasing)) +
                slideOutHorizontally(animationSpec = tween(240, easing = FastOutSlowInEasing)) { it / 5 }
        }
    ) {
        composable(
            route = DestinasiOnboarding.route,
            enterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(280, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                    scaleOut(targetScale = 0.98f, animationSpec = tween(200, easing = FastOutSlowInEasing))
            }
        ) {
            OnboardingScreen(
                onFinish = {
                    viewModel.completeOnboarding()
                    val user = uiState.currentUser
                    if (user != null) {
                        navigateRoot(routeForRole(user.role))
                    } else {
                        navigateRoot(DestinasiLogin.route)
                    }
                }
            )
        }

        composable(
            route = DestinasiLogin.route,
            enterTransition = {
                fadeIn(tween(280, easing = FastOutSlowInEasing)) +
                    scaleIn(initialScale = 0.96f, animationSpec = tween(280, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(tween(200, easing = FastOutSlowInEasing)) +
                    scaleOut(targetScale = 0.98f, animationSpec = tween(200, easing = FastOutSlowInEasing))
            }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                LoginScreen(
                    themeMode = uiState.themeMode,
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                    onLogin = { identifier, password ->
                        val result = viewModel.login(identifier, password)
                        if (result is AuthResult.Success) {
                            navigateRoot(routeForRole(result.user.role))
                        }
                        result
                    },
                    onOpenOnboarding = {
                        viewModel.reopenOnboarding()
                        navController.navigate(DestinasiOnboarding.route)
                    }
                )
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .navigationBarsPadding()
                )
            }
        }

        composable(DestinasiMahasiswa.route) {
            val user = uiState.currentUser ?: return@composable
            val takenCourses = viewModel.getCoursesForCurrentMahasiswa()
            val feed = viewModel.getBroadcastsForCurrentMahasiswa()
            MahasiswaHomeScreen(
                currentUser = user,
                broadcasts = feed,
                courses = takenCourses,
                isRefreshing = uiState.isRefreshing,
                isOffline = uiState.isOffline,
                snackbarHostState = snackbarHostState,
                onRefresh = { viewModel.refreshFeed() },
                onBroadcastClick = { msg ->
                    viewModel.markBroadcastRead(msg.id)
                    navController.navigate("${DestinasiDetailBroadcast.route}/${msg.id}")
                },
                onMarkAllRead = { viewModel.markAllBroadcastsRead() },
                notificationsEnabled = uiState.notificationsEnabled,
                onToggleNotifications = { viewModel.setNotificationsEnabled(it) },
                themeMode = uiState.themeMode,
                onThemeModeChange = { viewModel.setThemeMode(it) },
                onReplayOnboarding = {
                    viewModel.reopenOnboarding()
                    navController.navigate(DestinasiOnboarding.route)
                },
                onLogout = {
                    viewModel.logout()
                    navigateRoot(DestinasiLogin.route)
                }
            )
        }

        composable(DestinasiDosen.route) {
            val user = uiState.currentUser ?: return@composable
            val taughtCourses = viewModel.getCoursesForCurrentDosen()
            DosenHomeScreen(
                currentUser = user,
                taughtCourses = taughtCourses,
                broadcasts = uiState.broadcasts,
                isOffline = uiState.isOffline,
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.refreshFeed() },
                snackbarHostState = snackbarHostState,
                onBroadcastClick = { msg ->
                    navController.navigate("${DestinasiDetailBroadcast.route}/${msg.id}")
                },
                onCreateBroadcastClick = {
                    navController.navigate(DestinasiBroadcastEntry.route)
                },
                onEditBroadcastClick = { msg ->
                    navController.navigate("${DestinasiBroadcastEdit.route}/${msg.id}")
                },
                onDeleteBroadcast = { id ->
                    viewModel.deleteBroadcast(id)
                },
                notificationsEnabled = uiState.notificationsEnabled,
                onToggleNotifications = { viewModel.setNotificationsEnabled(it) },
                themeMode = uiState.themeMode,
                onThemeModeChange = { viewModel.setThemeMode(it) },
                onReplayOnboarding = {
                    viewModel.reopenOnboarding()
                    navController.navigate(DestinasiOnboarding.route)
                },
                onLogout = {
                    viewModel.logout()
                    navigateRoot(DestinasiLogin.route)
                }
            )
        }

        composable(DestinasiAdmin.route) {
            val user = uiState.currentUser ?: return@composable
            AdminHomeScreen(
                currentUser = user,
                users = uiState.users,
                courses = uiState.courses,
                krsEntries = uiState.krsEntries,
                isOffline = uiState.isOffline,
                isRefreshing = uiState.isRefreshing,
                onRefresh = { viewModel.refreshFeed() },
                snackbarHostState = snackbarHostState,
                onAddUser = { nama, nomorInduk, email, password, role, prodi, isActive, kodeMk, namaMk, semester, kelas, courseAssignments ->
                    viewModel.addUser(
                        nama, nomorInduk, email, password, role, prodi, isActive,
                        kodeMk, namaMk, semester, kelas, courseAssignments
                    )
                },
                onUpdateUser = { userId, nama, nomorInduk, email, role, prodi, isActive, courseAssignments ->
                    viewModel.updateUser(
                        userId, nama, nomorInduk, email, role, prodi, isActive, courseAssignments
                    )
                },
                onImportCsv = { csvText, defaultRole ->
                    viewModel.importUsersCsv(csvText, defaultRole)
                },
                onToggleUserActive = { userId ->
                    viewModel.toggleUserActive(userId)
                },
                onResetPassword = { userId, newPassword ->
                    viewModel.resetUserPassword(userId, newPassword)
                },
                onDeleteUser = { userId ->
                    viewModel.deleteUser(userId)
                },
                notificationsEnabled = uiState.notificationsEnabled,
                onToggleNotifications = { viewModel.setNotificationsEnabled(it) },
                themeMode = uiState.themeMode,
                onThemeModeChange = { viewModel.setThemeMode(it) },
                onReplayOnboarding = {
                    viewModel.reopenOnboarding()
                    navController.navigate(DestinasiOnboarding.route)
                },
                onLogout = {
                    viewModel.logout()
                    navigateRoot(DestinasiLogin.route)
                }
            )
        }

        composable(
            route = DestinasiDetailBroadcast.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiDetailBroadcast.broadcastIdArg) {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val broadcastId = backStackEntry.arguments?.getString(DestinasiDetailBroadcast.broadcastIdArg)
            val message = uiState.broadcasts.firstOrNull { it.id == broadcastId }
            val activeUser = uiState.currentUser
            if (message != null && activeUser != null) {
                BroadcastDetailScreen(
                    message = message,
                    currentUserId = activeUser.id,
                    canReact = activeUser.role == UserRole.MAHASISWA,
                    onToggleReaction = { emoji ->
                        viewModel.toggleBroadcastReaction(message.id, emoji)
                    },
                    onBack = { navController.navigateUp() }
                )
            } else {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    EmptyStateView(
                        title = androidx.compose.ui.res.stringResource(com.example.projectpam.R.string.detail_not_found_title),
                        subtitle = androidx.compose.ui.res.stringResource(com.example.projectpam.R.string.detail_not_found_subtitle)
                    )
                }
            }
        }

        composable(
            route = DestinasiBroadcastEntry.route,
            enterTransition = {
                slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 5 } +
                    fadeIn(tween(240, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(tween(180, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(tween(220, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
                slideOutVertically(tween(240, easing = FastOutSlowInEasing)) { it / 5 } +
                    fadeOut(tween(190, easing = FastOutSlowInEasing))
            }
        ) {
            val taughtCourses = viewModel.getCoursesForCurrentDosen()
            CreateBroadcastScreen(
                taughtCourses = taughtCourses,
                editingMessage = null,
                onBack = { navController.popBackStack() },
                onSubmit = { course, category, judul, isi, targetKelas, attachmentUri, attachmentName ->
                    viewModel.createBroadcast(course, category, judul, isi, targetKelas, attachmentUri, attachmentName)
                    navController.popBackStack()
                }
            )
        }

        composable(
            route = DestinasiBroadcastEdit.routeWithArgs,
            arguments = listOf(
                navArgument(DestinasiBroadcastEdit.broadcastIdArg) {
                    type = NavType.StringType
                }
            ),
            enterTransition = {
                slideInVertically(tween(300, easing = FastOutSlowInEasing)) { it / 5 } +
                    fadeIn(tween(240, easing = FastOutSlowInEasing))
            },
            exitTransition = {
                fadeOut(tween(180, easing = FastOutSlowInEasing))
            },
            popEnterTransition = {
                fadeIn(tween(220, easing = FastOutSlowInEasing))
            },
            popExitTransition = {
                slideOutVertically(tween(240, easing = FastOutSlowInEasing)) { it / 5 } +
                    fadeOut(tween(190, easing = FastOutSlowInEasing))
            }
        ) { backStackEntry ->
            val broadcastId = backStackEntry.arguments?.getString(DestinasiBroadcastEdit.broadcastIdArg)
            val editingMessage = uiState.broadcasts.firstOrNull { it.id == broadcastId }
            val taughtCourses = viewModel.getCoursesForCurrentDosen()
            CreateBroadcastScreen(
                taughtCourses = taughtCourses,
                editingMessage = editingMessage,
                onBack = { navController.popBackStack() },
                onSubmit = { course, category, judul, isi, targetKelas, attachmentUri, attachmentName ->
                    if (editingMessage != null) {
                        viewModel.updateBroadcast(
                            messageId = editingMessage.id,
                            course = course,
                            category = category,
                            judul = judul,
                            isi = isi,
                            targetKelas = targetKelas,
                            attachmentUri = attachmentUri,
                            attachmentName = attachmentName
                        )
                    }
                    navController.popBackStack()
                }
            )
        }
    }
}
