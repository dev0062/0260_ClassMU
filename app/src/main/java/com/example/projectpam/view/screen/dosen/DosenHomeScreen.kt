package com.example.projectpam.view.screen.dosen

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.CourseInfo
import com.example.projectpam.model.domain.UserModel
import com.example.projectpam.utils.ClassMuUtils
import com.example.projectpam.viewmodel.mapper.labelRes
import com.example.projectpam.view.components.ActiveFilterBanner
import com.example.projectpam.view.components.BottomNavItem
import com.example.projectpam.view.components.CategoryTag
import com.example.projectpam.view.components.ClassMuSearchField
import com.example.projectpam.view.components.EditedTag
import com.example.projectpam.view.components.EditorialPanelHeader
import com.example.projectpam.view.components.EditorialSectionHeader
// import com.example.projectpam.view.components.EditorialTopBarV4
// import com.example.projectpam.view.components.EditorialUnderlineTabRow
import com.example.projectpam.view.components.EmptyStateView
import com.example.projectpam.view.components.FilterChipRow
import com.example.projectpam.view.components.FloatingCenterAction
// import com.example.projectpam.view.components.GroupedSurfaceContainer
import com.example.projectpam.view.components.HeaderSearchIconButton
import com.example.projectpam.view.components.OfflineStatusBanner
import com.example.projectpam.view.components.ReactionSummaryPill
import com.example.projectpam.view.components.StitchBottomNavBar
import com.example.projectpam.view.components.TargetClassBadge
import com.example.projectpam.view.screen.profile.ProfileScreen
import com.example.projectpam.view.theme.ClassMuTheme
import com.example.projectpam.view.theme.MonoSmallTextStyle

// --- Tema/Layout V2 Dosen sebelumnya (dinonaktifkan untuk Opsi 4 Reimagined) ---
// Sebelumnya memakai: EditorialPanelHeader + ClassMuSearchField permanen + FilterChipRow + DosenHistoryCard terpisah.

/**
 * Dashboard Dosen — Opsi 4 Reimagined (Editorial Grouped Surface):
 * Header ringkas dengan tombol pencarian expandable, tab MK bergaris bawah tipis,
 * riwayat terkirim menyatu rapi dalam GroupedSurface, dan floating 3-slot navbar (+ tengah).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DosenHomeScreen(
    currentUser: UserModel,
    taughtCourses: List<CourseInfo>,
    broadcasts: List<BroadcastMessage>,
    isOffline: Boolean = false,
    isRefreshing: Boolean = false,
    onRefresh: () -> Unit = {},
    snackbarHostState: SnackbarHostState,
    onBroadcastClick: (BroadcastMessage) -> Unit,
    onCreateBroadcastClick: () -> Unit,
    onEditBroadcastClick: (BroadcastMessage) -> Unit,
    onDeleteBroadcast: (String) -> Unit,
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
    var selectedCourseId by remember { mutableStateOf<String?>(null) }
    var pendingDeleteMessage by remember { mutableStateOf<BroadcastMessage?>(null) }

    val ownBroadcasts = remember(broadcasts, currentUser.id) {
        broadcasts.filter { it.dosenId == currentUser.id }
    }
    val hasActiveFilter = searchQuery.isNotBlank() || selectedCourseId != null

    val dosenBroadcasts = remember(ownBroadcasts, searchQuery, selectedCourseId) {
        ownBroadcasts.filter { msg ->
            val matchesCourse = selectedCourseId == null || msg.idMk == selectedCourseId
            val matchesQuery = searchQuery.isBlank() ||
                msg.judul.contains(searchQuery, ignoreCase = true) ||
                msg.isi.contains(searchQuery, ignoreCase = true) ||
                msg.namaMatkul.contains(searchQuery, ignoreCase = true)
            matchesCourse && matchesQuery
        }
    }

    fun resetFilters() {
        searchQuery = ""
        searchExpanded = false
        selectedCourseId = null
    }

    val navItems = listOf(
        BottomNavItem(
            label = stringResource(R.string.nav_broadcast),
            selectedIcon = Icons.Filled.Campaign,
            unselectedIcon = Icons.Outlined.Campaign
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
            Surface(color = MaterialTheme.colorScheme.background) {
                Column(modifier = Modifier.statusBarsPadding()) {
                    AnimatedContent(
                        targetState = selectedTab,
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(140))
                        },
                        label = "dosenHeaderV4"
                    ) { tab ->
                        if (tab == 0) {
                            Column {
                                EditorialPanelHeader(
                                    eyebrowText = stringResource(R.string.brand_eyebrow_dosen),
                                    eyebrowColor = MaterialTheme.colorScheme.onBackground,
                                    title = stringResource(R.string.dosen_panel_title),
                                    subtitle = "${currentUser.nama} · ${stringResource(R.string.dosen_courses_pill, taughtCourses.size)}",
                                    trailingContent = {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(8.dp),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = ClassMuUtils.activePeriodLabel(),
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                    modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.5.dp)
                                                )
                                            }
                                            // Search button expandable gaya V4
                                            HeaderSearchIconButton(
                                                isExpanded = searchExpanded || searchQuery.isNotBlank(),
                                                onClick = {
                                                    if (searchExpanded) {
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

                                // Expandable Search Bar gaya V4
                                AnimatedVisibility(
                                    visible = searchExpanded || searchQuery.isNotBlank(),
                                    enter = expandVertically(tween(220)) + fadeIn(tween(180)),
                                    exit = shrinkVertically(tween(180)) + fadeOut(tween(140))
                                ) {
                                    ClassMuSearchField(
                                        query = searchQuery,
                                        onQueryChange = { searchQuery = it },
                                        placeholder = stringResource(R.string.dosen_search_placeholder),
                                        modifier = Modifier.padding(start = 16.dp, end = 16.dp, bottom = 8.dp)
                                    )
                                }

                                // --- Header V4 sebelumnya (dinonaktifkan dengan //) ---
                                // EditorialTopBarV4(...)
                                // EditorialUnderlineTabRow(...)
                            }
                        } else {
                            EditorialPanelHeader(
                                eyebrowText = stringResource(R.string.brand_eyebrow_profile),
                                eyebrowColor = MaterialTheme.colorScheme.onBackground,
                                title = stringResource(R.string.profile_title),
                                trailingContent = {
                                    Surface(
                                        shape = RoundedCornerShape(8.dp),
                                        color = MaterialTheme.colorScheme.primaryContainer
                                    ) {
                                        Text(
                                            text = stringResource(R.string.role_dosen),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                                            modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                                        )
                                    }
                                }
                            )
                        }
                    }
                    if (isOffline) {
                        OfflineStatusBanner()
                    }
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
                label = "dosenTabTransition",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
                if (tab == 1) {
                    ProfileScreen(
                        user = currentUser,
                        relatedCourses = taughtCourses,
                        isOffline = isOffline,
                        notificationsEnabled = notificationsEnabled,
                        onToggleNotifications = onToggleNotifications,
                        themeMode = themeMode,
                        onThemeModeChange = onThemeModeChange,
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
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            // Filter Chip Mata Kuliah (V2)
                            item {
                                val courseOptions: List<String?> = listOf(null) + taughtCourses.map { it.idMk }
                                FilterChipRow(
                                    items = courseOptions,
                                    selectedItem = selectedCourseId,
                                    itemLabel = { id ->
                                        if (id == null) {
                                            stringResource(R.string.dosen_all_mk)
                                        } else {
                                            taughtCourses.firstOrNull { it.idMk == id }?.nama ?: id
                                        }
                                    },
                                    onItemSelected = { selectedCourseId = it }
                                )
                            }

                            if (hasActiveFilter) {
                                item {
                                    ActiveFilterBanner(
                                        shownCount = dosenBroadcasts.size,
                                        totalCount = ownBroadcasts.size,
                                        onReset = ::resetFilters,
                                        modifier = Modifier.padding(horizontal = 18.dp)
                                    )
                                }
                            }

                            item {
                                EditorialSectionHeader(
                                    leftLabel = stringResource(R.string.dosen_history_title),
                                    rightLabel = stringResource(R.string.dosen_message_count, dosenBroadcasts.size)
                                )
                            }

                            if (dosenBroadcasts.isEmpty()) {
                                item {
                                    EmptyStateView(
                                        title = stringResource(R.string.dosen_empty_title),
                                        subtitle = stringResource(R.string.dosen_empty_subtitle),
                                        actionLabel = if (hasActiveFilter) {
                                            stringResource(R.string.action_reset_filter)
                                        } else {
                                            null
                                        },
                                        onAction = if (hasActiveFilter) ::resetFilters else null,
                                        modifier = Modifier.padding(horizontal = 18.dp)
                                    )
                                }
                            } else {
                                // Hybrid: Header & Tab Underline V4 + Card Satuan V2 (DosenHistoryCard)
                                items(dosenBroadcasts, key = { it.id }) { message ->
                                    DosenHistoryCard(
                                        message = message,
                                        onClick = { onBroadcastClick(message) },
                                        onEdit = { onEditBroadcastClick(message) },
                                        onDelete = { pendingDeleteMessage = message },
                                        modifier = Modifier
                                            .animateItem()
                                            .padding(horizontal = 16.dp)
                                    )
                                }

                                // --- Layout V4 Grouped Surface sebelumnya (dinonaktifkan sesuai permintaan) ---
                                // item(key = "dosen_grouped_history") {
                                //     GroupedSurfaceContainer(
                                //         modifier = Modifier.padding(horizontal = 16.dp)
                                //     ) {
                                //         dosenBroadcasts.forEachIndexed { idx, message ->
                                //             if (idx > 0) {
                                //                 HorizontalDivider(
                                //                     thickness = 0.75.dp,
                                //                     color = ClassMuTheme.colors.cardBorder.copy(alpha = 0.7f)
                                //                 )
                                //             }
                                //             GroupedDosenBroadcastRow(
                                //                 message = message,
                                //                 onClick = { onBroadcastClick(message) },
                                //                 onEdit = { onEditBroadcastClick(message) },
                                //                 onDelete = { pendingDeleteMessage = message }
                                //             )
                                //         }
                                //     }
                                // }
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
                    contentDescription = stringResource(R.string.dosen_fab_create),
                    icon = Icons.Outlined.Add,
                    onClick = onCreateBroadcastClick
                ),
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }

    pendingDeleteMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { pendingDeleteMessage = null },
            shape = RoundedCornerShape(24.dp),
            containerColor = MaterialTheme.colorScheme.surface,
            title = {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.WarningAmber,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(24.dp)
                    )
                    Text(
                        text = stringResource(R.string.dosen_delete_dialog_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            },
            text = {
                Text(
                    text = stringResource(R.string.dosen_delete_dialog_body, msg.judul),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            },
            dismissButton = {
                OutlinedButton(
                    onClick = { pendingDeleteMessage = null },
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text(stringResource(R.string.action_cancel))
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onDeleteBroadcast(msg.id)
                        pendingDeleteMessage = null
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error,
                        contentColor = MaterialTheme.colorScheme.onError
                    )
                ) {
                    Text(stringResource(R.string.dosen_delete_confirm))
                }
            }
        )
    }
}

@Composable
private fun DosenHistoryCard(
    message: BroadcastMessage,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ClassMuTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ext.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CategoryTag(category = message.kategori)
                    TargetClassBadge(kelas = message.kelas)
                    if (message.isEdited) {
                        EditedTag()
                    }
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.MoreVert,
                            contentDescription = stringResource(R.string.dosen_menu_options),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false }
                    ) {
                        DropdownMenuItem(
                            text = { Text(stringResource(R.string.dosen_menu_edit)) },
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
                                    text = stringResource(R.string.dosen_menu_delete),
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

            Text(
                text = message.namaMatkul,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                Text(
                    text = message.judul,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = message.isi,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }

            HorizontalDivider(
                thickness = 0.5.dp,
                color = ext.cardBorder.copy(alpha = 0.75f)
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.createdAt,
                    style = MonoSmallTextStyle,
                    color = MaterialTheme.colorScheme.outline
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    ReactionSummaryPill(message = message)
                    if (message.hasAttachment) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Image,
                                    contentDescription = stringResource(R.string.label_photo),
                                    tint = MaterialTheme.colorScheme.onPrimaryContainer,
                                    modifier = Modifier.size(12.dp)
                                )
                                Text(
                                    text = stringResource(R.string.label_photo),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }
                    Icon(
                        imageVector = Icons.Outlined.ChevronRight,
                        contentDescription = stringResource(R.string.card_tap_detail_hint),
                        tint = MaterialTheme.colorScheme.outline,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

// --- Row Grouped V4 sebelumnya (dipertahankan sebagai referensi //) ---
@Composable
private fun GroupedDosenBroadcastRow(
    message: BroadcastMessage,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val ext = ClassMuTheme.colors
    var menuExpanded by remember { mutableStateOf(false) }

    val categoryColor = when (message.kategori) {
        BroadcastCategory.JADWAL -> ext.categoryJadwalFg
        BroadcastCategory.TUGAS -> ext.categoryTugasFg
        BroadcastCategory.RUANGAN -> ext.categoryRuanganFg
        BroadcastCategory.UMUM -> ext.categoryUmumFg
    }
    val classText = if (message.kelas.isBlank() || message.kelas.equals("ALL", ignoreCase = true)) {
        stringResource(R.string.broadcast_all_classes)
    } else {
        stringResource(R.string.broadcast_class_badge, message.kelas.uppercase())
    }
    val editedSuffix = if (message.isEdited) " · ${stringResource(R.string.label_edited)}" else ""

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(start = 14.dp, end = 6.dp, top = 10.dp, bottom = 11.dp),
        verticalArrangement = Arrangement.spacedBy(3.5.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = stringResource(message.kategori.labelRes),
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold,
                    color = categoryColor
                )
                Text(
                    text = "· ${message.namaMatkul} · $classText$editedSuffix",
                    style = MaterialTheme.typography.labelSmall,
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
                        contentDescription = stringResource(R.string.dosen_menu_options),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuExpanded,
                    onDismissRequest = { menuExpanded = false }
                ) {
                    DropdownMenuItem(
                        text = { Text(stringResource(R.string.dosen_menu_edit)) },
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
                                text = stringResource(R.string.dosen_menu_delete),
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

        Text(
            text = message.judul,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 11.dp)
        )

        Text(
            text = message.isi,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(end = 11.dp)
        )

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = 11.dp, top = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val dateLine = if (message.hasAttachment) {
                "${message.createdAt} · ${stringResource(R.string.label_photo)}"
            } else {
                message.createdAt
            }
            Text(
                text = dateLine,
                style = MonoSmallTextStyle,
                color = MaterialTheme.colorScheme.outline
            )
            ReactionSummaryPill(message = message)
        }
    }
}
