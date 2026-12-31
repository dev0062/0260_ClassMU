package com.example.projectpam.view.screen.mahasiswa

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.KeyboardArrowDown
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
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
import com.example.projectpam.view.components.BroadcastCard
import com.example.projectpam.view.components.ClassMuSearchField
import com.example.projectpam.view.components.CrimsonBannerHeaderContainer
import com.example.projectpam.view.components.EditorialPanelHeader
import com.example.projectpam.view.components.EmptyStateView
import com.example.projectpam.view.components.FilterChipRow
import com.example.projectpam.view.components.HeaderSearchIconButton
import com.example.projectpam.view.components.OfflineStatusBanner
import com.example.projectpam.view.components.ParallaxFilterScrollScaffold
import com.example.projectpam.view.components.StitchBottomNavBar
import com.example.projectpam.view.screen.profile.ProfileScreen
import com.example.projectpam.view.theme.ClassMuTheme
import com.example.projectpam.view.theme.MaroonPrimary

/**
 * Beranda Mahasiswa Editorial Minimalis (REQ-MHS-1..5):
 * Status koneksi real-time, filter MK & kategori dengan indikator reset 1-ketuk,
 * kartu pengumuman ber-affordance jelas, dan navigasi bawah dengan badge belum dibaca.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MahasiswaHomeScreen(
    currentUser: UserModel,
    broadcasts: List<BroadcastMessage>,
    courses: List<CourseInfo>,
    isRefreshing: Boolean,
    isOffline: Boolean = false,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onBroadcastClick: (BroadcastMessage) -> Unit,
    onMarkAllRead: () -> Unit,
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
    var selectedCategory by remember { mutableStateOf<BroadcastCategory?>(null) }
    var courseDropdownExpanded by remember { mutableStateOf(false) }

    val unreadCount = broadcasts.count { !it.isReadBy(currentUser.id) }
    val hasActiveFilter = searchQuery.isNotBlank() || selectedCourseId != null || selectedCategory != null

    val filteredBroadcasts = remember(
        broadcasts,
        searchQuery,
        selectedCourseId,
        selectedCategory
    ) {
        broadcasts.filter { msg ->
            val matchesCourse = selectedCourseId == null || msg.idMk == selectedCourseId
            val matchesCategory = selectedCategory == null || msg.kategori == selectedCategory
            val matchesQuery = searchQuery.isBlank() ||
                msg.judul.contains(searchQuery, ignoreCase = true) ||
                msg.isi.contains(searchQuery, ignoreCase = true) ||
                msg.namaMatkul.contains(searchQuery, ignoreCase = true)
            matchesCourse && matchesCategory && matchesQuery
        }
    }

    fun resetFilters() {
        searchQuery = ""
        searchExpanded = false
        selectedCourseId = null
        selectedCategory = null
    }

    val navItems = listOf(
        BottomNavItem(
            label = stringResource(R.string.nav_home),
            selectedIcon = Icons.Filled.Home,
            unselectedIcon = Icons.Outlined.Home,
            badgeCount = unreadCount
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
                        label = "mahasiswaHeaderTransition"
                    ) { tab ->
                        if (tab == 0) {
                            EditorialPanelHeader(
                                eyebrowText = stringResource(
                                    R.string.brand_eyebrow_mahasiswa,
                                    ClassMuUtils.activePeriodLabel()
                                ),
                                title = stringResource(R.string.mahasiswa_header_info),
                                subtitle = "${currentUser.nama} · ${currentUser.nomorInduk}",
                                onBanner = true,
                                searchExpanded = searchExpanded || searchQuery.isNotBlank(),
                                searchQuery = searchQuery,
                                onSearchQueryChange = { searchQuery = it },
                                searchPlaceholder = stringResource(R.string.mahasiswa_search_placeholder),
                                onCloseSearch = {
                                    searchQuery = ""
                                    searchExpanded = false
                                },
                                trailingContent = {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AnimatedVisibility(
                                            visible = unreadCount > 0,
                                            enter = scaleIn(tween(180)) + fadeIn(tween(180)),
                                            exit = scaleOut(tween(150)) + fadeOut(tween(150))
                                        ) {
                                            Surface(
                                                modifier = Modifier
                                                    .clip(CircleShape)
                                                    .clickable(onClick = onMarkAllRead),
                                                shape = CircleShape,
                                                color = Color.White,
                                                shadowElevation = 2.dp
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.DoneAll,
                                                        contentDescription = stringResource(R.string.mahasiswa_mark_all_read),
                                                        tint = MaroonPrimary,
                                                        modifier = Modifier.size(14.dp)
                                                    )
                                                    Text(
                                                        text = stringResource(R.string.mahasiswa_mark_all_read),
                                                        style = MaterialTheme.typography.labelSmall,
                                                        fontWeight = FontWeight.Bold,
                                                        color = MaroonPrimary
                                                    )
                                                }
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
                                            text = stringResource(R.string.role_mahasiswa),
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
                label = "mahasiswaTabTransition",
                modifier = Modifier.fillMaxSize()
            ) { tab ->
            if (tab == 1) {
                ProfileScreen(
                    user = currentUser,
                    relatedCourses = courses,
                    isOffline = isOffline,
                    notificationsEnabled = notificationsEnabled,
                    onToggleNotifications = onToggleNotifications,
                    themeMode = themeMode,
                    onThemeModeChange = onThemeModeChange,
                    onReplayOnboarding = onReplayOnboarding,
                    onLogout = onLogout
                )
            } else {
                val selectedCourseName = courses.firstOrNull { it.idMk == selectedCourseId }?.let { course ->
                    if (course.kelas.isNotBlank()) "${course.nama} (Kelas ${course.kelas})" else course.nama
                } ?: stringResource(R.string.mahasiswa_all_courses_count, courses.size)

                val listState = rememberLazyListState()

                PullToRefreshBox(
                    isRefreshing = isRefreshing,
                    onRefresh = onRefresh,
                    modifier = Modifier.fillMaxSize()
                ) {
                    ParallaxFilterScrollScaffold(
                        listState = listState,
                        filterContent = {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 12.dp, bottom = 12.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                // Compact course dropdown + unread counter
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(horizontal = 16.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Box(modifier = Modifier.weight(1f, fill = false)) {
                                        Surface(
                                            modifier = Modifier
                                                .clip(RoundedCornerShape(12.dp))
                                                .clickable { courseDropdownExpanded = true },
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surface,
                                            border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 13.dp, vertical = 8.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                                            ) {
                                                Text(
                                                    text = selectedCourseName,
                                                    style = MaterialTheme.typography.labelMedium,
                                                    color = MaterialTheme.colorScheme.onSurface,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Icon(
                                                    imageVector = Icons.Outlined.KeyboardArrowDown,
                                                    contentDescription = null,
                                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                                    modifier = Modifier.size(17.dp)
                                                )
                                            }
                                        }

                                        DropdownMenu(
                                            expanded = courseDropdownExpanded,
                                            onDismissRequest = { courseDropdownExpanded = false }
                                        ) {
                                            DropdownMenuItem(
                                                text = {
                                                    Text(stringResource(R.string.mahasiswa_all_courses_count, courses.size))
                                                },
                                                onClick = {
                                                    selectedCourseId = null
                                                    courseDropdownExpanded = false
                                                }
                                            )
                                            courses.forEach { course ->
                                                DropdownMenuItem(
                                                    text = {
                                                        Text(
                                                            if (course.kelas.isNotBlank()) {
                                                                "${course.nama} (Kelas ${course.kelas})"
                                                            } else {
                                                                course.nama
                                                            }
                                                        )
                                                    },
                                                    onClick = {
                                                        selectedCourseId = course.idMk
                                                        courseDropdownExpanded = false
                                                    }
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.width(12.dp))

                                    Text(
                                        text = if (unreadCount > 0) {
                                            stringResource(R.string.mahasiswa_unread_badge, unreadCount)
                                        } else {
                                            stringResource(R.string.mahasiswa_all_read_badge)
                                        },
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (unreadCount > 0) {
                                            MaterialTheme.colorScheme.primary
                                        } else {
                                            MaterialTheme.colorScheme.onSurfaceVariant
                                        }
                                    )
                                }

                                // Category filter chips
                                val categories: List<BroadcastCategory?> = listOf(null) + BroadcastCategory.entries
                                FilterChipRow(
                                    items = categories,
                                    selectedItem = selectedCategory,
                                    itemLabel = { category ->
                                        if (category == null) {
                                            stringResource(R.string.filter_all)
                                        } else {
                                            stringResource(category.labelRes)
                                        }
                                    },
                                    onItemSelected = { selectedCategory = it }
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
                            if (hasActiveFilter) {
                            item {
                                ActiveFilterBanner(
                                    shownCount = filteredBroadcasts.size,
                                    totalCount = broadcasts.size,
                                    onReset = ::resetFilters,
                                    modifier = Modifier.padding(horizontal = 16.dp)
                                )
                            }
                        }

                        if (filteredBroadcasts.isEmpty()) {
                            item {
                                EmptyStateView(
                                    title = stringResource(R.string.mahasiswa_empty_title),
                                    subtitle = stringResource(R.string.mahasiswa_empty_subtitle),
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
                            items(filteredBroadcasts, key = { it.id }) { message ->
                                BroadcastCard(
                                    message = message,
                                    isUnread = !message.isReadBy(currentUser.id),
                                    onClick = { onBroadcastClick(message) },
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
                modifier = Modifier.align(Alignment.BottomCenter)
            )
        }
    }
}
