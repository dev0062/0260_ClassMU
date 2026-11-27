package com.example.projectpam.ui.screen.mahasiswa

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.Logout
import androidx.compose.material.icons.outlined.Book
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.Room
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.projectpam.R
import com.example.projectpam.data.local.DummyData
import com.example.projectpam.data.model.BroadcastCategory
import com.example.projectpam.data.model.BroadcastMessage
import com.example.projectpam.data.model.CourseInfo
import com.example.projectpam.data.model.UserModel
import com.example.projectpam.ui.components.BroadcastCard
import com.example.projectpam.ui.components.ClassMuSearchField
import com.example.projectpam.ui.components.EmptyStateView
import com.example.projectpam.ui.components.FilterChipRow
import com.example.projectpam.ui.theme.ProjectPAMTheme

@Composable
fun MahasiswaHomeScreen(
    currentUser: UserModel,
    broadcasts: List<BroadcastMessage>,
    courses: List<CourseInfo>,
    onBroadcastClick: (BroadcastMessage) -> Unit,
    onMarkAllRead: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<BroadcastCategory?>(null) }
    var selectedCourseCode by remember { mutableStateOf<String?>(null) }

    val unreadCount = broadcasts.count { !it.isRead }

    val filteredBroadcasts = remember(broadcasts, searchQuery, selectedCategory, selectedCourseCode) {
        broadcasts
            .filter { msg ->
                val matchesCategory = selectedCategory == null || msg.kategori == selectedCategory
                val matchesCourse = selectedCourseCode == null || msg.kodeMatkul == selectedCourseCode
                val matchesQuery = searchQuery.isBlank() ||
                    msg.judul.contains(searchQuery, ignoreCase = true) ||
                    msg.isi.contains(searchQuery, ignoreCase = true) ||
                    msg.namaMatkul.contains(searchQuery, ignoreCase = true) ||
                    msg.namaDosen.contains(searchQuery, ignoreCase = true)
                matchesCategory && matchesCourse && matchesQuery
            }
            .sortedByDescending { it.isPinned }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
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
                                text = currentUser.nama,
                                style = MaterialTheme.typography.titleLarge,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = "${currentUser.nomorInduk} · ${currentUser.prodi}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                        ) {
                            IconButton(
                                onClick = onLogout,
                                modifier = Modifier.size(38.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Outlined.Logout,
                                    contentDescription = stringResource(R.string.action_logout),
                                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(19.dp)
                                )
                            }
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
                                imageVector = Icons.Outlined.Campaign,
                                contentDescription = stringResource(R.string.mahasiswa_tab_info)
                            )
                        },
                        label = { Text(stringResource(R.string.mahasiswa_tab_info)) },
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
                                imageVector = Icons.Outlined.Book,
                                contentDescription = stringResource(R.string.mahasiswa_tab_courses)
                            )
                        },
                        label = { Text(stringResource(R.string.mahasiswa_tab_courses)) },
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
                contentPadding = PaddingValues(top = 16.dp, bottom = 24.dp),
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
                        Column {
                            Text(
                                text = stringResource(R.string.mahasiswa_header_info),
                                style = MaterialTheme.typography.headlineSmall,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Text(
                                text = if (unreadCount > 0) {
                                    stringResource(R.string.mahasiswa_unread_summary, unreadCount, courses.size)
                                } else {
                                    stringResource(R.string.mahasiswa_all_read_summary, courses.size)
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (unreadCount > 0) {
                            TextButton(
                                onClick = onMarkAllRead,
                                contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp)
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

                if (selectedCourseCode != null) {
                    val activeCourse = courses.find { it.kode == selectedCourseCode }
                    item {
                        Surface(
                            modifier = Modifier.padding(horizontal = 20.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = stringResource(
                                        R.string.mahasiswa_course_filter_chip,
                                        activeCourse?.nama ?: selectedCourseCode.orEmpty()
                                    ),
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                IconButton(
                                    onClick = { selectedCourseCode = null },
                                    modifier = Modifier.size(22.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.Close,
                                        contentDescription = stringResource(R.string.mahasiswa_clear_course_filter),
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(15.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    val filterItems: List<BroadcastCategory?> = listOf(null) + BroadcastCategory.entries
                    FilterChipRow(
                        items = filterItems,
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
                            onClick = { onBroadcastClick(message) },
                            modifier = Modifier.padding(horizontal = 20.dp)
                        )
                    }
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Column {
                        Text(
                            text = stringResource(R.string.mahasiswa_courses_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = stringResource(R.string.mahasiswa_courses_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                items(courses, key = { it.kode }) { course ->
                    val count = broadcasts.count { it.kodeMatkul == course.kode }
                    val unread = broadcasts.count { it.kodeMatkul == course.kode && !it.isRead }
                    CourseCard(
                        course = course,
                        totalBroadcast = count,
                        unreadBroadcast = unread,
                        onClick = {
                            selectedCourseCode = course.kode
                            selectedCategory = null
                            selectedTab = 0
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun CourseCard(
    course: CourseInfo,
    totalBroadcast: Int,
    unreadBroadcast: Int,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = "${course.kode} · ${course.kelas}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                if (unreadBroadcast > 0) {
                    Text(
                        text = stringResource(R.string.mahasiswa_course_new_count, unreadBroadcast),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                } else {
                    Text(
                        text = stringResource(R.string.mahasiswa_course_info_count, totalBroadcast),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = course.nama,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                CourseMetaRow(icon = Icons.Outlined.PersonOutline, text = course.namaDosen)
                CourseMetaRow(icon = Icons.Outlined.Schedule, text = course.jadwal)
                CourseMetaRow(icon = Icons.Outlined.Room, text = course.ruang)
            }
        }
    }
}

@Composable
private fun CourseMetaRow(
    icon: ImageVector,
    text: String
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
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
            onBroadcastClick = {},
            onMarkAllRead = {},
            onLogout = {}
        )
    }
}
