package com.example.projectpam.view.screen.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.automirrored.outlined.MenuBook
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ToggleOff
import androidx.compose.material.icons.outlined.ToggleOn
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
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.KrsEntry
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.model.domain.UserSaveResult
import com.example.projectpam.viewmodel.mapper.labelRes
import com.example.projectpam.view.components.BottomNavItem
import com.example.projectpam.view.components.ClassMuLogoMark
import com.example.projectpam.view.components.ClassMuSearchField
import com.example.projectpam.view.components.EmptyStateView
import com.example.projectpam.view.components.FilterChipRow
import com.example.projectpam.view.components.InitialsAvatar
import com.example.projectpam.view.components.OfflineStatusBanner
import com.example.projectpam.view.components.RoleBadge
import com.example.projectpam.view.components.StitchBottomNavBar
import com.example.projectpam.view.components.classMuTonalTextFieldColors
import com.example.projectpam.view.screen.profile.ProfileScreen
import com.example.projectpam.view.theme.MonoSmallTextStyle
import com.example.projectpam.view.theme.RoleAdminBg
import com.example.projectpam.view.theme.RoleAdminFg
import com.example.projectpam.view.theme.RoleDosenBg
import com.example.projectpam.view.theme.RoleDosenFg
import com.example.projectpam.view.theme.RoleMahasiswaBg
import com.example.projectpam.view.theme.RoleMahasiswaFg
import com.example.projectpam.view.theme.SuccessGreen
import com.example.projectpam.view.theme.WarningAmber
import com.example.projectpam.utils.ClassMuUtils

/**
 * Manajemen Pengguna Admin bergaya Stitch (REQ-ADM-1..5):
 * Editorial white top bar + Slate (#0F172A) accent + search bar + role chips +
 * kartu user aksi inline (Edit, Reset, Aktif/Nonaktif, Hapus) + pill FAB "+ Tambah User".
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
        isActive: Boolean
    ) -> UserSaveResult,
    onUpdateUser: suspend (
        userId: String,
        nama: String,
        nomorInduk: String,
        email: String,
        role: UserRole,
        prodi: String,
        isActive: Boolean
    ) -> UserSaveResult,
    onToggleUserActive: (String) -> Unit,
    onResetPassword: (userId: String, newPassword: String) -> Unit,
    onDeleteUser: (String) -> Unit,
    onAddKrs: (nim: String, kodeMk: String, kelas: String) -> Unit = { _, _, _ -> },
    onDeleteKrs: (krsId: String) -> Unit = {},
    onAddCourse: (kodeMk: String, namaMk: String, semester: String, dosenNidn: String) -> Unit = { _, _, _, _ -> },
    onUpdateCourse: (courseId: String, kodeMk: String, namaMk: String, semester: String, dosenNidn: String) -> Unit = { _, _, _, _, _ -> },
    onDeleteCourse: (courseId: String) -> Unit = {},
    onReplayOnboarding: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var academicSubTab by remember { mutableIntStateOf(0) } // 0 = KRS, 1 = Mata Kuliah
    var searchQuery by remember { mutableStateOf("") }
    var krsSearchQuery by remember { mutableStateOf("") }
    var courseSearchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var showFormSheet by remember { mutableStateOf(false) }
    var showKrsFormSheet by remember { mutableStateOf(false) }
    var showCourseFormSheet by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserModel?>(null) }
    var editingCourse by remember { mutableStateOf<CourseInfo?>(null) }
    var pendingDeleteUser by remember { mutableStateOf<UserModel?>(null) }
    var pendingResetUser by remember { mutableStateOf<UserModel?>(null) }
    var pendingDeleteKrs by remember { mutableStateOf<KrsEntry?>(null) }
    var pendingDeleteCourse by remember { mutableStateOf<CourseInfo?>(null) }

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

    val studentUsers = remember(users) {
        users.filter { it.role == UserRole.MAHASISWA && it.isActive }
    }

    val dosenUsers = remember(users) {
        users.filter { it.role == UserRole.DOSEN && it.isActive }
    }

    val filteredCourses = remember(courses, courseSearchQuery) {
        courses.filter { course ->
            if (courseSearchQuery.isBlank()) return@filter true
            course.kode.contains(courseSearchQuery, ignoreCase = true) ||
                course.nama.contains(courseSearchQuery, ignoreCase = true) ||
                course.namaDosen.contains(courseSearchQuery, ignoreCase = true) ||
                course.semester.contains(courseSearchQuery, ignoreCase = true)
        }
    }

    val filteredKrs = remember(krsEntries, krsSearchQuery, users, courses) {
        krsEntries.filter { entry ->
            if (krsSearchQuery.isBlank()) return@filter true
            val studentName = entry.namaMahasiswa.ifBlank {
                users.firstOrNull { it.nomorInduk == entry.idMahasiswa || it.id == entry.idMahasiswa }?.nama.orEmpty()
            }
            val courseName = entry.namaMk.ifBlank {
                courses.firstOrNull { it.kode == entry.idMk || it.idMk == entry.idMk }?.nama.orEmpty()
            }
            studentName.contains(krsSearchQuery, ignoreCase = true) ||
                entry.idMahasiswa.contains(krsSearchQuery, ignoreCase = true) ||
                courseName.contains(krsSearchQuery, ignoreCase = true) ||
                entry.idMk.contains(krsSearchQuery, ignoreCase = true) ||
                entry.kelas.contains(krsSearchQuery, ignoreCase = true)
        }
    }

    val navItems = listOf(
        BottomNavItem(
            label = stringResource(R.string.nav_users),
            selectedIcon = Icons.Filled.Group,
            unselectedIcon = Icons.Outlined.Group
        ),
        BottomNavItem(
            label = stringResource(R.string.nav_krs),
            selectedIcon = Icons.AutoMirrored.Filled.MenuBook,
            unselectedIcon = Icons.AutoMirrored.Outlined.MenuBook
        ),
        BottomNavItem(
            label = stringResource(R.string.nav_profile),
            selectedIcon = Icons.Filled.Person,
            unselectedIcon = Icons.Outlined.Person
        )
    )

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    if (selectedTab == 0) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ClassMuLogoMark(
                                    size = 38.dp,
                                    cornerRadius = 12.dp,
                                    icon = Icons.Filled.AdminPanelSettings
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.admin_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = stringResource(R.string.admin_panel_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }

                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.admin_accounts_pill, filteredUsers.size),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    } else if (selectedTab == 1) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ClassMuLogoMark(
                                    size = 38.dp,
                                    cornerRadius = 12.dp,
                                    icon = Icons.AutoMirrored.Filled.MenuBook
                                )
                                Column {
                                    Text(
                                        text = stringResource(R.string.admin_academic_title),
                                        style = MaterialTheme.typography.titleLarge,
                                        color = MaterialTheme.colorScheme.onBackground
                                    )
                                    Text(
                                        text = stringResource(R.string.admin_academic_subtitle),
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = if (academicSubTab == 0) {
                                        stringResource(R.string.admin_krs_count_pill, filteredKrs.size)
                                    } else {
                                        stringResource(R.string.admin_course_count_pill, filteredCourses.size)
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = stringResource(R.string.profile_title),
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.role_admin),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }
                    if (isOffline) {
                        OfflineStatusBanner()
                    }
                }
            }
        },
        floatingActionButton = {
            if (selectedTab == 0) {
                ExtendedFloatingActionButton(
                    onClick = {
                        editingUser = null
                        showFormSheet = true
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.PersonAdd,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(R.string.admin_fab_add_user),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            } else if (selectedTab == 1) {
                ExtendedFloatingActionButton(
                    onClick = {
                        if (academicSubTab == 0) {
                            showKrsFormSheet = true
                        } else {
                            editingCourse = null
                            showCourseFormSheet = true
                        }
                    },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    shape = RoundedCornerShape(16.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.Add,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                    },
                    text = {
                        Text(
                            text = stringResource(
                                if (academicSubTab == 0) R.string.admin_krs_fab_add else R.string.admin_course_fab_add
                            ),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                )
            }
        },
        bottomBar = {
            StitchBottomNavBar(
                items = navItems,
                selectedIndex = selectedTab,
                onSelect = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        AnimatedContent(
            targetState = selectedTab,
            transitionSpec = {
                fadeIn(animationSpec = tween(180)) togetherWith fadeOut(animationSpec = tween(140))
            },
            label = "adminTabTransition",
            modifier = Modifier.padding(innerPadding)
        ) { tab ->
            if (tab == 2) {
                ProfileScreen(
                    user = currentUser,
                    relatedCourses = emptyList(),
                    isOffline = isOffline,
                    onReplayOnboarding = onReplayOnboarding,
                    onLogout = onLogout
                )
            } else if (tab == 1) {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Segmented switcher: KRS Mahasiswa | Mata Kuliah
                        item {
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(4.dp),
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    listOf(
                                        0 to stringResource(R.string.admin_academic_tab_krs),
                                        1 to stringResource(R.string.admin_academic_tab_courses)
                                    ).forEach { (idx, label) ->
                                        val isActive = academicSubTab == idx
                                        val pillBg by animateColorAsState(
                                            targetValue = if (isActive) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.surface
                                            },
                                            animationSpec = tween(160),
                                            label = "academicSegBg"
                                        )
                                        val pillFg by animateColorAsState(
                                            targetValue = if (isActive) {
                                                MaterialTheme.colorScheme.onPrimary
                                            } else {
                                                MaterialTheme.colorScheme.onSurfaceVariant
                                            },
                                            animationSpec = tween(160),
                                            label = "academicSegFg"
                                        )
                                        Surface(
                                            modifier = Modifier
                                                .weight(1f)
                                                .clip(CircleShape)
                                                .clickable { academicSubTab = idx },
                                            shape = CircleShape,
                                            color = pillBg
                                        ) {
                                            Box(
                                                contentAlignment = Alignment.Center,
                                                modifier = Modifier.padding(vertical = 9.dp)
                                            ) {
                                                Text(
                                                    text = label,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = pillFg
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        if (academicSubTab == 0) {
                            item {
                                ClassMuSearchField(
                                    query = krsSearchQuery,
                                    onQueryChange = { krsSearchQuery = it },
                                    placeholder = stringResource(R.string.admin_krs_search_placeholder),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                            if (filteredKrs.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        title = stringResource(R.string.admin_krs_empty_title),
                                        subtitle = stringResource(R.string.admin_krs_empty_subtitle),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            } else {
                                items(filteredKrs, key = { it.idKrs }) { entry ->
                                    val resolvedStudentName = entry.namaMahasiswa.ifBlank {
                                        users.firstOrNull {
                                            it.nomorInduk == entry.idMahasiswa || it.id == entry.idMahasiswa
                                        }?.nama ?: entry.idMahasiswa
                                    }
                                    val resolvedCourseName = entry.namaMk.ifBlank {
                                        courses.firstOrNull {
                                            it.kode == entry.idMk || it.idMk == entry.idMk
                                        }?.nama ?: entry.idMk
                                    }
                                    AdminKrsCard(
                                        entry = entry,
                                        studentName = resolvedStudentName,
                                        courseName = resolvedCourseName,
                                        onDelete = { pendingDeleteKrs = entry },
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        } else {
                            item {
                                ClassMuSearchField(
                                    query = courseSearchQuery,
                                    onQueryChange = { courseSearchQuery = it },
                                    placeholder = stringResource(R.string.admin_course_search_placeholder),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                            if (filteredCourses.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        title = stringResource(R.string.admin_course_empty_title),
                                        subtitle = stringResource(R.string.admin_course_empty_subtitle),
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            } else {
                                items(filteredCourses, key = { it.idMk }) { course ->
                                    AdminCourseCard(
                                        course = course,
                                        onEdit = {
                                            editingCourse = course
                                            showCourseFormSheet = true
                                        },
                                        onDelete = { pendingDeleteCourse = course },
                                        modifier = Modifier.padding(horizontal = 16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            } else {
                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(top = 4.dp, bottom = 96.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        item {
                            ClassMuSearchField(
                                query = searchQuery,
                                onQueryChange = { searchQuery = it },
                                placeholder = stringResource(R.string.admin_search_placeholder),
                                modifier = Modifier.padding(horizontal = 16.dp)
                            )
                        }

                        // Compact role stats summary strip
                        item {
                            val totalCount = users.size
                            val mhsCount = users.count { it.role == UserRole.MAHASISWA }
                            val dosenCount = users.count { it.role == UserRole.DOSEN }
                            Surface(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp),
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp, vertical = 12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    AdminStatCell(
                                        label = stringResource(R.string.admin_stat_total),
                                        value = totalCount,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdminStatCell(
                                        label = stringResource(R.string.admin_stat_mahasiswa),
                                        value = mhsCount,
                                        modifier = Modifier.weight(1f)
                                    )
                                    AdminStatCell(
                                        label = stringResource(R.string.admin_stat_dosen),
                                        value = dosenCount,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }

                        item {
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

                        if (filteredUsers.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = stringResource(R.string.admin_empty_title),
                                    subtitle = stringResource(R.string.admin_empty_subtitle),
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        } else {
                            items(filteredUsers, key = { it.id }) { user ->
                                AdminUserCard(
                                    user = user,
                                    isCurrentUser = user.id == currentUser.id,
                                    onEdit = {
                                        editingUser = user
                                        showFormSheet = true
                                    },
                                    onResetPassword = { pendingResetUser = user },
                                    onToggleActive = { onToggleUserActive(user.id) },
                                    onDelete = { pendingDeleteUser = user },
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showFormSheet) {
        UserFormSheet(
            initialUser = editingUser,
            onDismiss = { showFormSheet = false },
            onSubmitAdd = { nama, nomorInduk, email, password, role, prodi, isActive ->
                val result = onAddUser(nama, nomorInduk, email, password, role, prodi, isActive)
                if (result is UserSaveResult.Success) {
                    showFormSheet = false
                }
                result
            },
            onSubmitEdit = { userId, nama, nomorInduk, email, role, prodi, isActive ->
                val result = onUpdateUser(userId, nama, nomorInduk, email, role, prodi, isActive)
                if (result is UserSaveResult.Success) {
                    showFormSheet = false
                }
                result
            }
        )
    }

    if (showCourseFormSheet) {
        CourseFormSheet(
            initialCourse = editingCourse,
            lecturers = dosenUsers,
            onDismiss = { showCourseFormSheet = false },
            onSubmitAdd = { kodeMk, namaMk, semester, dosenNidn ->
                onAddCourse(kodeMk, namaMk, semester, dosenNidn)
                showCourseFormSheet = false
            },
            onSubmitEdit = { courseId, kodeMk, namaMk, semester, dosenNidn ->
                onUpdateCourse(courseId, kodeMk, namaMk, semester, dosenNidn)
                showCourseFormSheet = false
            }
        )
    }

    pendingDeleteCourse?.let { course ->
        AlertDialog(
            onDismissRequest = { pendingDeleteCourse = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.admin_course_delete_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.admin_course_delete_body, course.nama, course.kode),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDeleteCourse = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteCourse(course.idMk)
                        pendingDeleteCourse = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            }
        )
    }

    if (showKrsFormSheet) {
        KrsFormSheet(
            students = studentUsers,
            courses = courses,
            onDismiss = { showKrsFormSheet = false },
            onSubmit = { nim, kodeMk, kelas ->
                onAddKrs(nim, kodeMk, kelas)
                showKrsFormSheet = false
            }
        )
    }

    pendingDeleteKrs?.let { entry ->
        val studentLabel = entry.namaMahasiswa.ifBlank { entry.idMahasiswa }
        val courseLabel = entry.namaMk.ifBlank { entry.idMk }
        AlertDialog(
            onDismissRequest = { pendingDeleteKrs = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Text(
                    text = stringResource(R.string.admin_krs_delete_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            },
            text = {
                Text(
                    text = stringResource(
                        R.string.admin_krs_delete_body,
                        studentLabel,
                        courseLabel,
                        entry.kelas
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDeleteKrs = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteKrs(entry.idKrs)
                        pendingDeleteKrs = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            }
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
                        visualTransformation = PasswordVisualTransformation(),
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
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(2.dp)
    ) {
        Text(
            text = value.toString(),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AdminUserCard(
    user: UserModel,
    isCurrentUser: Boolean,
    onEdit: () -> Unit,
    onResetPassword: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    val idPrefix = when (user.role) {
        UserRole.MAHASISWA -> stringResource(R.string.user_form_id_nim)
        UserRole.DOSEN -> stringResource(R.string.user_form_id_nidn)
        UserRole.ADMIN -> stringResource(R.string.user_form_id_admin)
    }

    val (avatarBg, avatarFg) = when (user.role) {
        UserRole.MAHASISWA -> RoleMahasiswaBg to RoleMahasiswaFg
        UserRole.DOSEN -> RoleDosenBg to RoleDosenFg
        UserRole.ADMIN -> RoleAdminBg to RoleAdminFg
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .alpha(if (user.isActive) 1f else 0.72f),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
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
                verticalArrangement = Arrangement.spacedBy(4.dp)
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
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    RoleBadge(role = user.role)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(7.dp)
                                .clip(CircleShape)
                                .background(if (user.isActive) SuccessGreen else WarningAmber)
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

@Composable
private fun AdminKrsCard(
    entry: KrsEntry,
    studentName: String,
    courseName: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            InitialsAvatar(
                name = studentName,
                containerColor = RoleMahasiswaBg,
                contentColor = RoleMahasiswaFg,
                size = 42.dp
            )
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = studentName,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "NIM ${entry.idMahasiswa} · ${entry.idMk}",
                    style = MonoSmallTextStyle,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = courseName,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    if (entry.kelas.isNotBlank()) {
                        Surface(
                            shape = CircleShape,
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Text(
                                text = stringResource(R.string.broadcast_class_badge, entry.kelas.uppercase()),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                            )
                        }
                    }
                }
            }
            IconButton(onClick = onDelete) {
                Icon(
                    imageVector = Icons.Outlined.Delete,
                    contentDescription = stringResource(R.string.action_delete),
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun KrsFormSheet(
    students: List<UserModel>,
    courses: List<CourseInfo>,
    onDismiss: () -> Unit,
    onSubmit: (nim: String, kodeMk: String, kelas: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedStudent by remember(students) { mutableStateOf(students.firstOrNull()) }
    var selectedCourse by remember(courses) { mutableStateOf(courses.firstOrNull()) }
    var kelasInput by remember { mutableStateOf("A") }
    var studentMenuExpanded by remember { mutableStateOf(false) }
    var courseMenuExpanded by remember { mutableStateOf(false) }
    val quickKelasChoices = listOf("A", "B", "C", "D", "AA", "AB", "AD")

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(R.string.admin_krs_form_title),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.admin_krs_form_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Pilih Mahasiswa
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.admin_krs_select_student),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = students.isNotEmpty()) { studentMenuExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedStudent?.let { "${it.nama} (${it.nomorInduk})" }
                                    ?: stringResource(R.string.admin_krs_select_student_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = studentMenuExpanded,
                        onDismissRequest = { studentMenuExpanded = false }
                    ) {
                        students.forEach { student ->
                            DropdownMenuItem(
                                text = { Text("${student.nama} (${student.nomorInduk})") },
                                onClick = {
                                    selectedStudent = student
                                    studentMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Pilih Mata Kuliah
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.admin_krs_select_course),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = courses.isNotEmpty()) { courseMenuExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedCourse?.let { "${it.kode} · ${it.nama}" }
                                    ?: stringResource(R.string.admin_krs_select_course_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = courseMenuExpanded,
                        onDismissRequest = { courseMenuExpanded = false }
                    ) {
                        courses.forEach { course ->
                            DropdownMenuItem(
                                text = { Text("${course.kode} · ${course.nama} (Sem ${course.semester})") },
                                onClick = {
                                    selectedCourse = course
                                    courseMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            // Pilih Kelas Cepat (Prodi & MKWU) + Input Bebas 1-2 Huruf
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.admin_krs_select_class),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    quickKelasChoices.forEach { kls ->
                        val isSelected = kelasInput.trim().equals(kls, ignoreCase = true)
                        val bgColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.primary
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            },
                            animationSpec = tween(durationMillis = 150),
                            label = "krsKelasBg"
                        )
                        val fgColor by animateColorAsState(
                            targetValue = if (isSelected) {
                                MaterialTheme.colorScheme.onPrimary
                            } else {
                                MaterialTheme.colorScheme.onSurfaceVariant
                            },
                            animationSpec = tween(durationMillis = 150),
                            label = "krsKelasFg"
                        )
                        Surface(
                            modifier = Modifier
                                .clip(CircleShape)
                                .clickable { kelasInput = kls },
                            shape = CircleShape,
                            color = bgColor
                        ) {
                            Text(
                                text = kls,
                                style = MaterialTheme.typography.labelMedium,
                                color = fgColor,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = kelasInput,
                    onValueChange = { raw ->
                        val cleaned = raw.filter { it.isLetterOrDigit() }.uppercase().take(2)
                        kelasInput = cleaned
                    },
                    placeholder = {
                        Text(
                            text = stringResource(R.string.admin_krs_class_placeholder),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.outline
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(14.dp),
                    colors = classMuTonalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Button(
                onClick = {
                    val student = selectedStudent ?: return@Button
                    val course = selectedCourse ?: return@Button
                    val cleanKelas = kelasInput.trim().uppercase()
                    if (cleanKelas.isNotEmpty()) {
                        onSubmit(student.nomorInduk, course.kode, cleanKelas)
                    }
                },
                enabled = selectedStudent != null && selectedCourse != null && kelasInput.trim().length in 1..2,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = stringResource(R.string.admin_krs_submit),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun AdminCourseCard(
    course: CourseInfo,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 16.dp, end = 8.dp, top = 14.dp, bottom = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer
            ) {
                Text(
                    text = course.kode,
                    style = MonoSmallTextStyle,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = course.nama,
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Semester ${course.semester} · ${course.namaDosen.ifBlank { course.idDosen }}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun CourseFormSheet(
    initialCourse: CourseInfo?,
    lecturers: List<UserModel>,
    onDismiss: () -> Unit,
    onSubmitAdd: (kodeMk: String, namaMk: String, semester: String, dosenNidn: String) -> Unit,
    onSubmitEdit: (courseId: String, kodeMk: String, namaMk: String, semester: String, dosenNidn: String) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val isEditMode = initialCourse != null
    var kodeMk by remember(initialCourse) { mutableStateOf(initialCourse?.kode ?: "") }
    var namaMk by remember(initialCourse) { mutableStateOf(initialCourse?.nama ?: "") }
    var semester by remember(initialCourse) { mutableStateOf(initialCourse?.semester ?: "5") }
    var selectedLecturer by remember(initialCourse, lecturers) {
        mutableStateOf(
            if (initialCourse != null) {
                lecturers.firstOrNull {
                    it.id == initialCourse.idDosen || it.nomorInduk == initialCourse.idDosen
                } ?: lecturers.firstOrNull()
            } else {
                lecturers.firstOrNull()
            }
        )
    }
    var lecturerMenuExpanded by remember { mutableStateOf(false) }

    val semesterInt = semester.trim().toIntOrNull()
    val isFormValid = kodeMk.trim().length in 1..10 &&
        namaMk.trim().length in 1..50 &&
        semesterInt != null && semesterInt in 1..14 &&
        selectedLecturer != null

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = stringResource(
                        if (isEditMode) R.string.admin_course_form_edit_title else R.string.admin_course_form_add_title
                    ),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = stringResource(R.string.admin_course_form_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.admin_course_code_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = kodeMk,
                    onValueChange = { if (it.length <= 10) kodeMk = it.uppercase() },
                    enabled = !isEditMode,
                    placeholder = { Text(stringResource(R.string.admin_course_code_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Characters),
                    shape = RoundedCornerShape(14.dp),
                    colors = classMuTonalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.admin_course_name_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = namaMk,
                    onValueChange = { if (it.length <= 50) namaMk = it },
                    placeholder = { Text(stringResource(R.string.admin_course_name_placeholder)) },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = classMuTonalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.admin_course_semester_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                OutlinedTextField(
                    value = semester,
                    onValueChange = { raw ->
                        semester = raw.filter { it.isDigit() }.take(2)
                    },
                    placeholder = { Text(stringResource(R.string.admin_course_semester_placeholder)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    colors = classMuTonalTextFieldColors(),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            // Pilih Dosen Pengampu
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = stringResource(R.string.admin_course_lecturer_label),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Box(modifier = Modifier.fillMaxWidth()) {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable(enabled = lecturers.isNotEmpty()) { lecturerMenuExpanded = true },
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 14.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = selectedLecturer?.let { "${it.nama} (${it.nomorInduk})" }
                                    ?: stringResource(R.string.admin_course_lecturer_placeholder),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = Icons.Outlined.KeyboardArrowDown,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    DropdownMenu(
                        expanded = lecturerMenuExpanded,
                        onDismissRequest = { lecturerMenuExpanded = false }
                    ) {
                        lecturers.forEach { dosen ->
                            DropdownMenuItem(
                                text = { Text("${dosen.nama} (${dosen.nomorInduk})") },
                                onClick = {
                                    selectedLecturer = dosen
                                    lecturerMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Button(
                onClick = {
                    val lecturer = selectedLecturer ?: return@Button
                    if (isEditMode && initialCourse != null) {
                        onSubmitEdit(initialCourse.idMk, kodeMk.trim(), namaMk.trim(), semester.trim(), lecturer.nomorInduk)
                    } else {
                        onSubmitAdd(kodeMk.trim(), namaMk.trim(), semester.trim(), lecturer.nomorInduk)
                    }
                },
                enabled = isFormValid,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
            ) {
                Text(
                    text = stringResource(
                        if (isEditMode) R.string.action_save_changes else R.string.admin_course_submit_add
                    ),
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
