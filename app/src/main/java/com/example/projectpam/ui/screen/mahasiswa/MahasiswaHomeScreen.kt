package com.example.projectpam.ui.screen.mahasiswa

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.data.local.DummyData
import com.example.projectpam.domain.model.BroadcastCategory
import com.example.projectpam.domain.model.BroadcastMessage
import com.example.projectpam.domain.model.CourseInfo
import com.example.projectpam.domain.model.UserModel
import com.example.projectpam.presentation.mapper.labelRes
import com.example.projectpam.ui.components.BroadcastCard
import com.example.projectpam.ui.components.ClassMuSearchField
import com.example.projectpam.ui.components.EmptyStateView
import com.example.projectpam.ui.components.FilterChipRow
import com.example.projectpam.ui.screen.profile.ProfileScreen
import com.example.projectpam.ui.theme.ProjectPAMTheme

/**
 * Layar utama Mahasiswa sesuai REQ-MHS-1..5 & SRS 4.1 (Bottom Navigation: Beranda & Profil).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MahasiswaHomeScreen(
    currentUser: UserModel,
    broadcasts: List<BroadcastMessage>,
    courses: List<CourseInfo>,
    isRefreshing: Boolean,
    snackbarHostState: SnackbarHostState,
    onRefresh: () -> Unit,
    onBroadcastClick: (BroadcastMessage) -> Unit,
    onMarkAllRead: () -> Unit,
    onReplayOnboarding: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCourseId by remember { mutableStateOf<String?>(null) }
    var selectedCategory by remember { mutableStateOf<BroadcastCategory?>(null) }

    val unreadCount = broadcasts.count { !it.isReadBy(currentUser.id) }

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
                msg.isi.contains(searchQuery, ignoreCase = true)
            matchesCourse && matchesCategory && matchesQuery
        }
    }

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
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = if (selectedTab == 0) {
                                    stringResource(R.string.mahasiswa_header_info)
                                } else {
                                    stringResource(R.string.profile_title)
                                },
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${currentUser.nama} · ${currentUser.nomorInduk}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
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
                                imageVector = Icons.Outlined.Home,
                                contentDescription = stringResource(R.string.nav_home)
                            )
                        },
                        label = { Text(stringResource(R.string.nav_home)) },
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
            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(top = 14.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = if (unreadCount > 0) {
                                    stringResource(R.string.mahasiswa_unread_summary, unreadCount, courses.size)
                                } else {
                                    stringResource(R.string.mahasiswa_all_read_summary, courses.size)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (unreadCount > 0) {
                                TextButton(
                                    onClick = onMarkAllRead,
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp)
                                ) {
                                    Text(
                                        text = stringResource(R.string.mahasiswa_mark_all_read),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                            }
                        }
                    }

                    item {
                        ClassMuSearchField(
                            query = searchQuery,
                            onQueryChange = { searchQuery = it },
                            placeholder = stringResource(R.string.mahasiswa_search_placeholder),
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.mahasiswa_filter_course_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            val courseItems: List<CourseInfo?> = listOf(null) + courses
                            FilterChipRow(
                                items = courseItems,
                                selectedItem = courses.find { it.idMk == selectedCourseId },
                                itemLabel = { course ->
                                    course?.nama ?: stringResource(R.string.filter_all_courses)
                                },
                                onSelect = { selectedCourseId = it?.idMk }
                            )
                        }
                    }

                    item {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                text = stringResource(R.string.mahasiswa_filter_category_label),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                            val categoryItems: List<BroadcastCategory?> =
                                listOf(null) + BroadcastCategory.entries
                            FilterChipRow(
                                items = categoryItems,
                                selectedItem = selectedCategory,
                                itemLabel = { category ->
                                    if (category == null) {
                                        stringResource(R.string.filter_all)
                                    } else {
                                        stringResource(category.labelRes)
                                    }
                                },
                                onSelect = { selectedCategory = it }
                            )
                        }
                    }

                    if (filteredBroadcasts.isEmpty()) {
                        item {
                            EmptyStateView(
                                title = stringResource(R.string.mahasiswa_empty_title),
                                subtitle = stringResource(R.string.mahasiswa_empty_subtitle)
                            )
                        }
                    } else {
                        items(filteredBroadcasts, key = { it.id }) { message ->
                            BroadcastCard(
                                message = message,
                                isUnread = !message.isReadBy(currentUser.id),
                                onClick = { onBroadcastClick(message) },
                                modifier = Modifier.padding(horizontal = 20.dp)
                            )
                        }
                    }
                }
            }
        } else {
            ProfileScreen(
                user = currentUser,
                relatedCourses = courses,
                onReplayOnboarding = onReplayOnboarding,
                onLogout = onLogout,
                modifier = Modifier.padding(innerPadding)
            )
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun MahasiswaHomePreview() {
    ProjectPAMTheme(darkTheme = false) {
        MahasiswaHomeScreen(
            currentUser = DummyData.initialUsers.first(),
            broadcasts = DummyData.initialBroadcasts,
            courses = DummyData.initialCourses,
            isRefreshing = false,
            snackbarHostState = remember { SnackbarHostState() },
            onRefresh = {},
            onBroadcastClick = {},
            onMarkAllRead = {},
            onReplayOnboarding = {},
            onLogout = {}
        )
    }
}
