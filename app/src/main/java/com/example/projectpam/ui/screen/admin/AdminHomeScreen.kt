package com.example.projectpam.ui.screen.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.Block
import androidx.compose.material.icons.outlined.CheckCircleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Group
import androidx.compose.material.icons.outlined.Key
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.PersonAdd
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.VerticalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.data.local.DummyData
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.domain.model.UserRole
import com.example.projectpam.domain.model.UserSaveResult
import com.example.projectpam.presentation.mapper.labelRes
import com.example.projectpam.ui.components.ClassMuSearchField
import com.example.projectpam.ui.components.EmptyStateView
import com.example.projectpam.ui.components.FilterChipRow
import com.example.projectpam.ui.components.InitialsAvatar
import com.example.projectpam.ui.components.RoleBadge
import com.example.projectpam.ui.screen.profile.ProfileScreen
import com.example.projectpam.ui.theme.ProjectPAMTheme
import com.example.projectpam.ui.theme.RoleAdminBg
import com.example.projectpam.ui.theme.RoleAdminFg
import com.example.projectpam.ui.theme.RoleDosenBg
import com.example.projectpam.ui.theme.RoleDosenFg
import com.example.projectpam.ui.theme.RoleMahasiswaBg
import com.example.projectpam.ui.theme.RoleMahasiswaFg
import com.example.projectpam.utils.ClassMuUtils

/**
 * Dashboard Admin sesuai REQ-ADM-1..5 & SRS 4.1 (Slate Gelap + Bottom Nav Pengguna & Profil).
 * Admin hanya mengelola data pengguna dan tidak memiliki akses broadcast.
 */
@Composable
fun AdminHomeScreen(
    currentUser: UserModel,
    users: List<UserModel>,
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
                user.nomorInduk.contains(searchQuery, ignoreCase = true)
            matchesRole && matchesQuery
        }
    }

    val totalMahasiswa = users.count { it.role == UserRole.MAHASISWA }
    val totalDosen = users.count { it.role == UserRole.DOSEN }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
        topBar = {
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedTab == 0) {
                                    stringResource(R.string.admin_title)
                                } else {
                                    stringResource(R.string.profile_title)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = stringResource(R.string.admin_subtitle_format, currentUser.nama),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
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
                    shape = RoundedCornerShape(14.dp),
                    icon = {
                        Icon(
                            imageVector = Icons.Outlined.PersonAdd,
                            contentDescription = null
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
            Column {
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp
                ) {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.Group,
                                contentDescription = stringResource(R.string.nav_users)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_users)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = {
                            Icon(
                                imageVector = Icons.Outlined.PersonOutline,
                                contentDescription = stringResource(R.string.nav_profile)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_profile)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = MaterialTheme.colorScheme.primary,
                            selectedTextColor = MaterialTheme.colorScheme.primary,
                            indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                            unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        if (selectedTab == 0) {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(top = 16.dp, bottom = 92.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 20.dp),
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            UserStatCell(
                                label = stringResource(R.string.admin_stat_total),
                                value = users.size.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier.height(32.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            UserStatCell(
                                label = stringResource(R.string.admin_stat_mahasiswa),
                                value = totalMahasiswa.toString(),
                                modifier = Modifier.weight(1f)
                            )
                            VerticalDivider(
                                modifier = Modifier.height(32.dp),
                                color = MaterialTheme.colorScheme.outlineVariant
                            )
                            UserStatCell(
                                label = stringResource(R.string.admin_stat_dosen),
                                value = totalDosen.toString(),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                item {
                    ClassMuSearchField(
                        query = searchQuery,
                        onQueryChange = { searchQuery = it },
                        placeholder = stringResource(R.string.admin_search_placeholder),
                        modifier = Modifier.padding(horizontal = 20.dp)
                    )
                }

                item {
                    val roleFilters: List<UserRole?> = listOf(null) + UserRole.entries
                    FilterChipRow(
                        items = roleFilters,
                        selectedItem = selectedRole,
                        itemLabel = { role ->
                            if (role == null) {
                                stringResource(R.string.filter_all)
                            } else {
                                stringResource(role.labelRes)
                            }
                        },
                        onSelect = { selectedRole = it }
                    )
                }

                if (filteredUsers.isEmpty()) {
                    item {
                        EmptyStateView(
                            title = stringResource(R.string.admin_empty_title),
                            subtitle = stringResource(R.string.admin_empty_subtitle)
                        )
                    }
                } else {
                    items(filteredUsers, key = { it.id }) { user ->
                        AdminUserCard(
                            user = user,
                            isSelf = user.id == currentUser.id,
                            onEdit = {
                                editingUser = user
                                showFormSheet = true
                            },
                            onResetPassword = { pendingResetUser = user },
                            onToggleActive = { onToggleUserActive(user.id) },
                            onDelete = { pendingDeleteUser = user },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }
            }
        } else {
            ProfileScreen(
                user = currentUser,
                relatedCourses = emptyList(),
                onReplayOnboarding = onReplayOnboarding,
                onLogout = onLogout,
                modifier = Modifier.padding(innerPadding)
            )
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

    if (pendingResetUser != null) {
        val target = pendingResetUser!!
        var newPassword by remember(target.id) { mutableStateOf("") }
        var showError by remember(target.id) { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { pendingResetUser = null },
            title = {
                Text(
                    text = stringResource(R.string.admin_reset_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = stringResource(R.string.admin_reset_dialog_body, target.nama, target.nomorInduk),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    OutlinedTextField(
                        value = newPassword,
                        onValueChange = {
                            newPassword = it
                            showError = false
                        },
                        label = { Text(stringResource(R.string.admin_reset_password_label)) },
                        placeholder = { Text(stringResource(R.string.admin_reset_password_placeholder)) },
                        isError = showError,
                        singleLine = true,
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (showError) {
                        Text(
                            text = stringResource(R.string.admin_reset_password_error),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        if (newPassword.trim().length < ClassMuUtils.MIN_PASSWORD_LENGTH) {
                            showError = true
                        } else {
                            onResetPassword(target.id, newPassword.trim())
                            pendingResetUser = null
                        }
                    }
                ) {
                    Text(stringResource(R.string.admin_reset_confirm))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingResetUser = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (pendingDeleteUser != null) {
        val target = pendingDeleteUser!!
        AlertDialog(
            onDismissRequest = { pendingDeleteUser = null },
            title = {
                Text(
                    text = stringResource(R.string.admin_delete_dialog_title),
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = stringResource(R.string.admin_delete_dialog_body, target.nama, target.nomorInduk),
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDeleteUser(target.id)
                        pendingDeleteUser = null
                    }
                ) {
                    Text(
                        text = stringResource(R.string.action_delete),
                        color = MaterialTheme.colorScheme.error
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDeleteUser = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}

@Composable
private fun UserStatCell(
    label: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = value,
            style = MaterialTheme.typography.headlineSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun AdminUserCard(
    user: UserModel,
    isSelf: Boolean,
    onEdit: () -> Unit,
    onResetPassword: () -> Unit,
    onToggleActive: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    var menuExpanded by remember(user.id) { mutableStateOf(false) }
    val (avatarBg, avatarFg) = when (user.role) {
        UserRole.MAHASISWA -> RoleMahasiswaBg to RoleMahasiswaFg
        UserRole.DOSEN -> RoleDosenBg to RoleDosenFg
        UserRole.ADMIN -> RoleAdminBg to RoleAdminFg
    }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                InitialsAvatar(
                    name = user.nama,
                    backgroundColor = avatarBg,
                    contentColor = avatarFg,
                    size = 42.dp
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = user.nama,
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (isSelf) {
                            Surface(
                                shape = RoundedCornerShape(6.dp),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Text(
                                    text = stringResource(R.string.admin_self_tag),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${user.nomorInduk} · ${user.prodi}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = user.email,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.admin_user_actions),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(19.dp)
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
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onEdit()
                            }
                        )
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.admin_menu_reset_password)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            onClick = {
                                menuExpanded = false
                                onResetPassword()
                            }
                        )
                        if (!isSelf) {
                            DropdownMenuItem(
                                text = {
                                    Text(
                                        stringResource(
                                            if (user.isActive) {
                                                R.string.admin_menu_deactivate
                                            } else {
                                                R.string.admin_menu_activate
                                            }
                                        )
                                    )
                                },
                                leadingIcon = {
                                    Icon(
                                        imageVector = if (user.isActive) {
                                            Icons.Outlined.Block
                                        } else {
                                            Icons.Outlined.CheckCircleOutline
                                        },
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                },
                                onClick = {
                                    menuExpanded = false
                                    onToggleActive()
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
                                        imageVector = Icons.Outlined.DeleteOutline,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(18.dp)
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

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                RoleBadge(role = user.role)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(7.dp)
                            .clip(CircleShape)
                            .background(
                                if (user.isActive) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.outline
                                }
                            )
                    )
                    Text(
                        text = stringResource(
                            if (user.isActive) {
                                R.string.admin_status_active
                            } else {
                                R.string.admin_status_inactive
                            }
                        ),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Medium,
                        color = if (user.isActive) {
                            MaterialTheme.colorScheme.primary
                        } else {
                            MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun AdminHomePreview() {
    val admin = DummyData.initialUsers.first { it.role == UserRole.ADMIN }
    ProjectPAMTheme(activeRole = UserRole.ADMIN, darkTheme = false) {
        AdminHomeScreen(
            currentUser = admin,
            users = DummyData.initialUsers,
            snackbarHostState = remember { SnackbarHostState() },
            onAddUser = { _, _, _, _, _, _, _ -> UserSaveResult.Success(admin) },
            onUpdateUser = { _, _, _, _, _, _, _ -> UserSaveResult.Success(admin) },
            onToggleUserActive = {},
            onResetPassword = { _, _ -> },
            onDeleteUser = {},
            onReplayOnboarding = {},
            onLogout = {}
        )
    }
}
