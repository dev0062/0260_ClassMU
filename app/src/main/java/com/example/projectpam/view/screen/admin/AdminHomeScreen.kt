package com.example.projectpam.view.screen.admin

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.LockReset
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.ToggleOff
import androidx.compose.material.icons.outlined.ToggleOn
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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.model.domain.CourseInfo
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
        kelas: String?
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
    notificationsEnabled: Boolean = true,
    onToggleNotifications: (Boolean) -> Unit = {},
    onReplayOnboarding: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedRole by remember { mutableStateOf<UserRole?>(null) }
    var showFormSheet by remember { mutableStateOf(false) }
    var editingUser by remember { mutableStateOf<UserModel?>(null) }
    var pendingDeleteUser by remember { mutableStateOf<UserModel?>(null) }
    var pendingResetUser by remember { mutableStateOf<UserModel?>(null) }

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
            if (tab == 1) {
                ProfileScreen(
                    user = currentUser,
                    relatedCourses = emptyList(),
                    isOffline = isOffline,
                    notificationsEnabled = notificationsEnabled,
                    onToggleNotifications = onToggleNotifications,
                    onReplayOnboarding = onReplayOnboarding,
                    onLogout = onLogout
                )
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
            availableCourses = courses,
            onDismiss = { showFormSheet = false },
            onSubmitAdd = { nama, nomorInduk, email, password, role, prodi, isActive, kodeMk, namaMk, semester, kelas ->
                val result = onAddUser(nama, nomorInduk, email, password, role, prodi, isActive, kodeMk, namaMk, semester, kelas)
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
