package com.example.projectpam.view.screen.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ToggleOff
import androidx.compose.material.icons.outlined.ToggleOn
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.CourseAssignmentInput
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.CsvImportResult
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.utils.ClassMuUtils
import com.example.projectpam.viewmodel.mapper.labelRes
import com.example.projectpam.view.components.ActiveFilterBanner
import com.example.projectpam.view.components.BottomNavItem
import com.example.projectpam.view.components.ClassMuSearchField
import com.example.projectpam.view.components.CrimsonBannerHeaderContainer
import com.example.projectpam.view.components.EditorialPanelHeader
import com.example.projectpam.view.components.EmptyStateView
import com.example.projectpam.view.components.FilterChipRow
import com.example.projectpam.view.components.FloatingCenterAction
import com.example.projectpam.view.components.HeaderSearchIconButton
import com.example.projectpam.view.components.InitialsAvatar
import com.example.projectpam.view.components.OfflineStatusBanner
import com.example.projectpam.view.components.ParallaxFilterScrollScaffold
import com.example.projectpam.view.components.RoleBadge
import com.example.projectpam.view.components.StitchBottomNavBar
import com.example.projectpam.view.components.classMuTonalTextFieldColors
import com.example.projectpam.view.screen.profile.ProfileScreen
import com.example.projectpam.view.theme.ClassMuTheme
import com.example.projectpam.view.theme.MaroonPrimary
import com.example.projectpam.view.theme.MonoLabelTextStyle
import com.example.projectpam.view.theme.MonoSmallTextStyle

/**
 * Manajemen Pengguna Admin Editorial Minimalis (REQ-ADM-1..5):
 * Panel 2 tab (Pengguna & Profil), statistik interaktif ketuk-untuk-filter,
 * status koneksi real-time, kartu akun dengan email & role badge adaptif.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminHomeScreen(
    currentUser: UserModel,
    users: List<UserModel>,
    courses: List<CourseInfo> = emptyList(),
    krsEntries: List<KrsEntry> = emptyList(),
    isOffline: Boolean = false,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    snackbarHostState: SnackbarHostState,
    onAddUser: suspend (
        nama: String,
        nomorInduk: String,
        email: String,
        password: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        kodeMk: String?,
        namaMk: String?,
        semester: String?,
        kelas: String?,
        courseAssignments: List<CourseAssignmentInput>
    ) -> UserSaveResult,
    onUpdateUser: suspend (
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean,
        courseAssignments: List<CourseAssignmentInput>?
    ) -> UserSaveResult,
    onImportCsv: suspend (csvText: String, defaultRole: UserRole?) -> CsvImportResult? = { _, _ -> null },
    onToggleUserActive: (String) -> Unit,
    onResetPassword: (userId: String, newPassword: String) -> Unit,
    onDeleteUser: (String) -> Unit,
    notificationsEnabled: Boolean = true,
    onToggleNotifications: (Boolean) -> Unit = {},
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    onThemeModeChange: (AppThemeMode) -> Unit = {},
    onReplayOnboarding: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchExpanded by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var showFormSheet by remember { mutableStateOf(false) }
    var showCsvSheet by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserModel?>(null) }
    var pendingDeleteUser by remember { mutableStateOf<UserModel?>(null) }
    var pendingResetUser by remember { mutableStateOf<UserModel?>(null) }

    val hasActiveFilter = searchQuery.isNotBlank() || selectedRole != null

    val filteredUsers = remember(users, searchQuery, selectedRole) {
        users.filter { user ->
            val matchesRole = selectedRole == null || user.role == selectedRole
            val matchesQuery = searchQuery.isBlank() ||
                user.nama.contains(searchQuery, ignoreCase = true) ||
                user.nomorInduk.contains(searchQuery, ignoreCase = true) ||
                user.email.contains(searchQuery, ignoreCase = true)
            matchesRole && matchesQuery
        }
    }

    fun resetFilters() {
        searchQuery = ""
        searchExpanded = false
        selectedRole = null
    }

    val navItems = listOf(
        BottomNavItem(
            label = stringResource(R.string.nav_users),
            selectedIcon = Icons.Filled.Group,
            unselectedIcon = Icons.Outlined.Group
        ),
        BottomNavItem(
            label = stringResource(R.string.nav_profile),
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = {
            SnackbarHost(
                hostState = snackbarHostState,
                modifier = Modifier.padding(bottom = 84.dp)
            )
        },
        topBar = {
            Column {
                CrimsonBannerHeaderContainer(
                    dimWatermark = selectedTab == 0 && (searchExpanded || searchQuery.isNotBlank())
                ) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                        },
                        label = "adminHeaderTransition"
                    ) { tab ->
                        if (tab == 0) {
                            EditorialPanelHeader(
                                eyebrowText = "${stringResource(R.string.brand_eyebrow_admin)} · ${ClassMuUtils.activePeriodLabel()}",
                                title = stringResource(R.string.admin_title),
                                subtitle = "${stringResource(R.string.admin_panel_subtitle)} · ${stringResource(R.string.admin_accounts_pill, users.size)}",
                                onBanner = true,
                                searchExpanded = searchExpanded || searchQuery.isNotBlank(),
                                searchQuery = searchQuery,
                                onSearchQueryChange = { searchQuery = it },
                                searchPlaceholder = stringResource(R.string.admin_search_placeholder),
                                onCloseSearch = {
                                    searchQuery = ""
                                    searchExpanded = false
                                },
                                trailingContent = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Surface(
                                            modifier = Modifier
                                                .clip(CircleShape)
                                                .clickable { showCsvSheet = true },
                                            shape = CircleShape,
                                            color = Color.White,
                                            shadowElevation = 2.dp
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.UploadFile,
                                                    contentDescription = "Import CSV",
                                                    tint = MaroonPrimary,
                                                    modifier = Modifier.size(15.dp)
                                                )
                                                Text(
                                                    text = "CSV",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    fontWeight = FontWeight.Bold,
                                                    color = MaroonPrimary
                                                )
                                            }
                                        }
                                        HeaderSearchIconButton(
                                            isExpanded = searchExpanded || searchQuery.isNotBlank(),
                                            onBanner = true,
                                            onClick = {
                                                if (searchExpanded || searchQuery.isNotBlank()) {
                                                    searchQuery = ""
                                                    searchExpanded = false
                                                } else {
                                                    searchExpanded = true
                                                }
                                            }
                                        )
                                    }
                                }
                            )
                        } else {
                            EditorialPanelHeader(
                                eyebrowText = stringResource(R.string.brand_eyebrow_profile),
                                title = stringResource(R.string.profile_title),
                                onBanner = true,
                                trailingContent = {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = Color.White,
                                        shadowElevation = 2.dp
                                    ) {
                                        Text(
                                            text = stringResource(R.string.role_admin),
                                            style = MaterialTheme.typography.labelSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaroonPrimary,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                }
                if (isOffline) {
                    OfflineStatusBanner()
                }
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            AnimatedContent(
                targetState = selectedTab,
                transitionSpec = {
                    val direction = if (targetState > initialState) 1 else -1
                    (slideInHorizontally(tween(260, easing = FastOutSlowInEasing)) { width -> direction * (width / 8) } +
                        fadeIn(tween(220))) togetherWith
                        (slideOutHorizontally(tween(200, easing = FastOutSlowInEasing)) { width -> -direction * (width / 10) } +
                            fadeOut(tween(150)))
                },
                label = "adminTabTransition",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
            if (tab == 1) {
                ProfileScreen(
                    user = currentUser,
                    relatedCourses = emptyList(),
                    isOffline = isOffline,
                    notificationsEnabled = notificationsEnabled,
                    onToggleNotifications = onToggleNotifications,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onReplayOnboarding = onReplayOnboarding,
                    onLogout = onLogout
                )
            } else {
                val listState = rememberLazyListState()

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    ParallaxFilterScrollScaffold(
                        listState = listState,
                        filterContent = {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 12.dp)
                            ) {
                                val roleOptions: List<UserRole?> = listOf(null) + UserRole.entries
                                FilterChipRow(
                                    items = roleOptions,
                                    selectedItem = selectedRole,
                                    itemLabel = { role ->
                                        if (role == null) {
                                            stringResource(R.string.filter_all)
                                        } else {
                                            stringResource(role.labelRes)
                                        }
                                    },
                                    onItemSelected = { selectedRole = it }
                                )
                            }
                        }
                    ) { topPadding ->
                        LazyColumn(
                            state = listState,
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(top = topPadding, bottom = 112.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            // Interactive role stats summary strip (tap to quick-filter)
                            item {
                                val totalCount = users.size
                                val mhsCount = users.count { it.role == UserRole.MAHASISWA }
                                val dosenCount = users.count { it.role == UserRole.DOSEN }
                                Surface(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    shape = RoundedCornerShape(18.dp),
                                    color = MaterialTheme.colorScheme.surface,
                                    border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(horizontal = 12.dp, vertical = 12.dp),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            AdminStatCell(
                                                label = stringResource(R.string.admin_stat_total),
                                                value = totalCount,
                                                isSelected = selectedRole == null,
                                                onClick = { selectedRole = null },
                                                modifier = Modifier.weight(1f)
                                            )
                                            AdminStatCell(
                                                label = stringResource(R.string.admin_stat_mahasiswa),
                                                value = mhsCount,
                                                isSelected = selectedRole == UserRole.MAHASISWA,
                                                onClick = {
                                                    selectedRole = if (selectedRole == UserRole.MAHASISWA) null else UserRole.MAHASISWA
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                            AdminStatCell(
                                                label = stringResource(R.string.admin_stat_dosen),
                                                value = dosenCount,
                                                isSelected = selectedRole == UserRole.DOSEN,
                                                onClick = {
                                                    selectedRole = if (selectedRole == UserRole.DOSEN) null else UserRole.DOSEN
                                                },
                                                modifier = Modifier.weight(1f)
                                            )
                                        }
                                        Text(
                                            text = stringResource(R.string.admin_stat_hint),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline,
                                            modifier = Modifier.padding(horizontal = 4.dp)
                                        )
                                    }
                                }
                            }

                            if (hasActiveFilter) {
                            item {
                                ActiveFilterBanner(
                                    shownCount = filteredUsers.size,
                                    totalCount = users.size,
                                    onReset = ::resetFilters,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }

                        if (filteredUsers.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = stringResource(R.string.admin_empty_title),
                                    subtitle = stringResource(R.string.admin_empty_subtitle),
                                    actionLabel = if (hasActiveFilter) {
                                        stringResource(R.string.action_reset_filter)
                                    } else {
                                        null
                                    },
                                    onAction = if (hasActiveFilter) ::resetFilters else null,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        } else {
                            items(filteredUsers, key = { it.id }) { user ->
                                val compactCourses = remember(user, courses, krsEntries) {
                                    buildCompactCourseTags(user, courses, krsEntries)
                                }
                                AdminUserCard(
                                    user = user,
                                    isCurrentUser = user.id == currentUser.id,
                                    courseTags = compactCourses,
                                    onEdit = {
                                        editingUser = user
                                        showFormSheet = true
                                    },
                                    onResetPassword = { pendingResetUser = user },
                                    onToggleActive = { onToggleUserActive(user.id) },
                                    onDelete = { pendingDeleteUser = user },
                                    modifier = Modifier
                                        .animateItem()
                                        .padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                    }
                }
            }
        }

            StitchBottomNavBar(
                items = navItems,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it },
                centerAction = FloatingCenterAction(
                    contentDescription = stringResource(R.string.admin_fab_add_user),
                    icon = Icons.Outlined.Add,
                    onClick = {
                        editingUser = null
                        showFormSheet = true
                    }
                ),
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    if (showFormSheet) {
        val editingCourseDetails = remember(editingUser, courses, krsEntries) {
            editingUser?.let { buildDetailedCourseLines(it, courses, krsEntries) } ?: emptyList()
        }
        UserFormSheet(
            initialUser = editingUser,
            isEditingSelf = editingUser?.id == currentUser.id,
            availableCourses = courses,
            allUsers = users,
            assignedCoursesSummary = editingCourseDetails,
            onDismiss = { showFormSheet = false },
            onSubmitAdd = { nama, nomorInduk, email, password, role, prodi, isActive, kodeMk, namaMk, semester, kelas, courseAssignments ->
                val result = onAddUser(
                    nama, nomorInduk, email, password, role, prodi, isActive,
                    kodeMk, namaMk, semester, kelas, courseAssignments
                )
                if (result is UserSaveResult.Success) {
                    showFormSheet = false
                }
                result
            },
            onSubmitEdit = { userId, nama, nomorInduk, email, role, prodi, isActive, courseAssignments ->
                val result = onUpdateUser(
                    userId, nama, nomorInduk, email, role, prodi, isActive, courseAssignments
                )
                if (result is UserSaveResult.Success) {
                    showFormSheet = false
                }
                result
            }
        )
    }

    if (showCsvSheet) {
        CsvImportSheet(
            onDismiss = { showCsvSheet = false },
            onImport = { csvText, defaultRole -> onImportCsv(csvText, defaultRole) }
        )
    }

    pendingDeleteUser?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDeleteUser = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.admin_delete_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.admin_delete_dialog_body, target.nama, target.nomorInduk),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDeleteUser = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteUser(target.id)
                        pendingDeleteUser = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.admin_delete_confirm))
                }
            }
        )
    }

    pendingResetUser?.let { target ->
        var newPass by remember(target.id) { mutableStateOf("") }
        var passVisible by remember(target.id) { mutableStateOf(false) }
        var passError by remember(target.id) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { pendingResetUser = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.admin_reset_dialog_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.admin_reset_dialog_body, target.nama, target.nomorInduk),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedTextField(
                        value = newPass,
                        onValueChange = {
                            newPass = it
                            passError = false
                        },
                        label = { Text(stringResource(R.string.admin_reset_password_label)) },
                        placeholder = { Text(stringResource(R.string.admin_reset_password_placeholder)) },
                        singleLine = true,
                        visualTransformation = if (passVisible) {
                            VisualTransformation.None
                        } else {
                            PasswordVisualTransformation()
                        },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        trailingIcon = {
                            IconButton(onClick = { passVisible = !passVisible }) {
                                Icon(
                                    imageVector = if (passVisible) {
                                        Icons.Outlined.VisibilityOff
                                    } else {
                                        Icons.Outlined.Visibility
                                    },
                                    contentDescription = stringResource(
                                        if (passVisible) {
                                            R.string.login_hide_password
                                        } else {
                                            R.string.login_show_password
                                        }
                                    ),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        },
                        isError = passError,
                        supportingText = if (passError) {
                            { Text(stringResource(R.string.admin_reset_password_error)) }
                        } else {
                            null
                        },
                        shape = RoundedCornerShape(14.dp),
                        colors = classMuTonalTextFieldColors(),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingResetUser = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (!ClassMuUtils.isStrongPassword(newPass)) {
                            passError = true
                        } else {
                            onResetPassword(target.id, newPass.trim())
                            pendingResetUser = null
                        }
                    },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.admin_reset_confirm))
                }
            }
        )
    }
}

@Composable
private fun AdminStatCell(
    label: String,
    value: Int,
    isSelected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val bgColor by animateColorAsState(
        targetValue = if (isSelected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f)
        },
        animationSpec = tween(180),
        label = "statCellBg"
    )
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        border = if (isSelected) {
            BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f))
        } else {
            null
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = value.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimaryContainer
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                }
            )
        }
    }
}

@Composable
private fun AdminUserCard(
    user: UserModel,
    isCurrentUser: Boolean,
    courseTags: List<String>,
    onEdit: () -> Unit,
    onResetPassword: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ClassMuTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val idPrefix = when (user.role) {
        UserRole.MAHASISWA -> stringResource(R.string.user_form_id_nim)
        UserRole.DOSEN -> stringResource(R.string.user_form_id_nidn)
        UserRole.ADMIN -> stringResource(R.string.user_form_id_admin)
    }

    val (avatarBg, avatarFg) = when (user.role) {
        UserRole.MAHASISWA -> ext.roleMahasiswaBg to ext.roleMahasiswaFg
        UserRole.DOSEN -> ext.roleDosenBg to ext.roleDosenFg
        UserRole.ADMIN -> ext.roleAdminBg to ext.roleAdminFg
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (user.isActive) 1f else 0.72f),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 15.dp, end = 6.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InitialsAvatar(
                name = user.nama,
                containerColor = avatarBg,
                contentColor = avatarFg,
                size = 44.dp
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = if (isCurrentUser) {
                        "${user.nama} (${stringResource(R.string.admin_self_tag)})"
                    } else {
                        user.nama
                    },
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "$idPrefix: ${user.nomorInduk}",
                    style = MonoSmallTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = user.email,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    modifier = Modifier.padding(top = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoleBadge(role = user.role)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (user.isActive) ext.successDot else ext.warningDot)
                        )
                        Text(
                            text = stringResource(
                                if (user.isActive) R.string.admin_status_active else R.string.admin_status_inactive
                            ),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                if (user.role == UserRole.DOSEN || user.role == UserRole.MAHASISWA) {
                    val summaryText = if (courseTags.isEmpty()) {
                        stringResource(
                            if (user.role == UserRole.DOSEN) {
                                R.string.admin_mk_dosen_empty
                            } else {
                                R.string.admin_mk_mhs_empty
                            }
                        )
                    } else {
                        val preview = courseTags.take(2).joinToString(" · ")
                        val extra = courseTags.size - 2
                        val prefix = if (user.role == UserRole.DOSEN) {
                            "${courseTags.size} MK"
                        } else {
                            "${courseTags.size} KRS"
                        }
                        if (extra > 0) {
                            "$prefix · $preview ${stringResource(R.string.admin_mk_more_suffix, extra)}"
                        } else {
                            "$prefix · $preview"
                        }
                    }
                    Surface(
                        modifier = Modifier.padding(top = 4.dp),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        border = BorderStroke(0.5.dp, ext.cardBorder)
                    ) {
                        Text(
                            text = summaryText,
                            style = MonoLabelTextStyle,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            Box {
                IconButton(onClick = { menuExpanded = true }) {
                    Icon(
                        imageVector = Icons.Outlined.MoreVert,
                        contentDescription = stringResource(R.string.admin_user_actions),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.admin_menu_edit)) },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Outlined.Edit,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary
                            )
                        },
                        onClick = {
                            menuExpanded = false
                            onEdit()
                        }
                    )
                    if (!isCurrentUser) {
                        DropdownMenuItem(
                            text = {
                                Text(
                                    stringResource(
                                        if (user.isActive) R.string.admin_menu_deactivate else R.string.admin_menu_activate
                                    )
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = if (user.isActive) Icons.Outlined.ToggleOff else Icons.Outlined.ToggleOn,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onToggleActive()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.admin_menu_reset_password)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.LockReset,
                                    contentDescription = null
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onResetPassword()
                            }
                        )
                        if (user.role != UserRole.MAHASISWA) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        text = stringResource(R.string.admin_menu_delete),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Outlined.Delete,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onDelete()
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun buildCompactCourseTags(
    user: UserModel,
    courses: List<CourseInfo>,
    krsEntries: List<KrsEntry>
): List<String> = when (user.role) {
    UserRole.DOSEN -> courses
        .filter {
            (it.idDosen == user.id || it.idDosen == user.nomorInduk) &&
                ClassMuUtils.isSemesterInActiveTerm(it.semester)
        }
        .map { c ->
            val cls = c.kelas.trim()
            if (cls.isNotBlank()) "${c.kode} ($cls)" else c.kode
        }
        .distinct()

    UserRole.MAHASISWA -> {
        val courseById = courses.associateBy { it.idMk }
        krsEntries
            .filter { k ->
                val matchesStudent = k.idMahasiswa == user.id || k.idMahasiswa == user.nomorInduk
                val sem = k.semester.ifBlank { courseById[k.idMk]?.semester.orEmpty() }
                matchesStudent && ClassMuUtils.isSemesterInActiveTerm(sem)
            }
            .map { k ->
                val code = courseById[k.idMk]?.kode?.ifBlank { k.idMk } ?: k.idMk
                val cls = k.kelas.trim()
                if (cls.isNotBlank()) "$code ($cls)" else code
            }
            .distinct()
    }

    UserRole.ADMIN -> emptyList()
}

private fun buildDetailedCourseLines(
    user: UserModel,
    courses: List<CourseInfo>,
    krsEntries: List<KrsEntry>
): List<String> = when (user.role) {
    UserRole.DOSEN -> courses
        .filter {
            (it.idDosen == user.id || it.idDosen == user.nomorInduk) &&
                ClassMuUtils.isSemesterInActiveTerm(it.semester)
        }
        .map { c ->
            buildString {
                append("${c.kode} · ${c.nama}")
                if (c.semester.isNotBlank()) append(" · Sem ${c.semester}")
                if (c.kelas.isNotBlank()) append(" · Kelas ${c.kelas}")
            }
        }

    UserRole.MAHASISWA -> {
        val courseById = courses.associateBy { it.idMk }
        krsEntries
            .filter { k ->
                val matchesStudent = k.idMahasiswa == user.id || k.idMahasiswa == user.nomorInduk
                val sem = k.semester.ifBlank { courseById[k.idMk]?.semester.orEmpty() }
                matchesStudent && ClassMuUtils.isSemesterInActiveTerm(sem)
            }
            .map { k ->
                val course = courseById[k.idMk]
                val code = course?.kode?.ifBlank { k.idMk } ?: k.idMk
                val name = k.namaMk.ifBlank { course?.nama.orEmpty() }
                val sem = k.semester.ifBlank { course?.semester.orEmpty() }
                buildString {
                    append(if (name.isNotBlank()) "$code · $name" else code)
                    if (sem.isNotBlank()) append(" · Sem $sem")
                    if (k.kelas.isNotBlank()) append(" · Kelas ${k.kelas}")
                }
            }
    }

    UserRole.ADMIN -> emptyList()
}
