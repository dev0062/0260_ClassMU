package com.example.projectpam.view.components

import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.filled.Campaign
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.Campaign
import androidx.compose.material.icons.outlined.ChevronRight
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.CloudOff
import androidx.compose.material.icons.outlined.Image
import androidx.compose.material.icons.outlined.RestartAlt
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextFieldColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.nestedscroll.NestedScrollConnection
import androidx.compose.ui.input.nestedscroll.NestedScrollSource
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.layout
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.zIndex
import com.example.projectpam.R
import com.example.projectpam.api.RetrofitApiClient
import com.example.projectpam.model.domain.BroadcastCategory
import com.example.projectpam.model.domain.BroadcastMessage
import com.example.projectpam.model.domain.UserRole
import com.example.projectpam.viewmodel.mapper.labelRes
import com.example.projectpam.view.theme.ClassMuTheme
import com.example.projectpam.view.theme.MaroonPrimary
import com.example.projectpam.view.theme.MonoLabelTextStyle
import com.example.projectpam.view.theme.MonoSmallTextStyle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import java.net.URL
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun ClassMuLogoMark(
    modifier: Modifier = Modifier,
    size: Dp = 40.dp,
    cornerRadius: Dp = 14.dp,
    framed: Boolean = true,
    shadowElevation: Dp = 0.dp,
    containerColor: Color = MaterialTheme.colorScheme.surface
) {
    if (!framed) {
        Image(
            painter = painterResource(id = R.drawable.logo_classmu),
            contentDescription = stringResource(R.string.app_name),
            contentScale = ContentScale.Fit,
            modifier = modifier.size(size)
        )
        return
    }
    Surface(
        modifier = modifier.size(size),
        shape = RoundedCornerShape(cornerRadius),
        color = containerColor,
        shadowElevation = shadowElevation,
        border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
    ) {
        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.padding(size * 0.16f)
        ) {
            Image(
                painter = painterResource(id = R.drawable.logo_classmu),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(size * 0.68f)
            )
        }
    }
}

/**
 * Bingkai Banner Crimson (Warna 2 · Classic UMY Crimson #BE123C) dengan Watermark Logo TI UMY:
 * Sudut bawah membulat 24.dp, watermark putih transparan bersih di ruang kanan-tengah
 * tepat di samping judul/subjudul sehingga tetap diam stabil saat laci pencarian memanjang.
 */
@Composable
fun CrimsonBannerHeaderContainer(
    dimWatermark: Boolean = false,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val watermarkAlpha by animateFloatAsState(
        targetValue = if (dimWatermark) 0.10f else 0.14f,
        animationSpec = tween(durationMillis = 260, easing = FastOutSlowInEasing),
        label = "tiWatermarkAlpha"
    )
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(bottomStart = 24.dp, bottomEnd = 24.dp),
        color = MaroonPrimary,
        shadowElevation = 4.dp
    ) {
        Box(modifier = Modifier.fillMaxWidth()) {
            // Watermark logo Ti UMY (tanpa teks) dipancang di samping judul/subjudul agar tidak ikut turun saat search drawer terbuka
            Image(
                painter = painterResource(id = R.drawable.watermark_ti_umy),
                contentDescription = null,
                contentScale = ContentScale.Fit,
                alpha = watermarkAlpha,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .statusBarsPadding()
                    .padding(top = 42.dp, end = 18.dp)
                    .size(68.dp)
            )
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
            ) {
                content()
            }
        }
    }
}

/**
 * Header Panel Editorial V2 dengan dukungan:
 * - Mode onBanner di atas CrimsonBannerHeaderContainer
 * - Opsi 4 · Elastic Spring Drawer (Ultra-Smooth): judul/subjudul tetap terlihat sementara
 *   laci pencarian meluncur keluar-masuk memakai interpolasi tinggi presisi + spring physics.
 */
@Composable
fun EditorialPanelHeader(
    eyebrowText: String,
    title: String,
    subtitle: String? = null,
    eyebrowColor: Color = MaterialTheme.colorScheme.primary,
    onBanner: Boolean = false,
    searchExpanded: Boolean = false,
    searchQuery: String = "",
    onSearchQueryChange: ((String) -> Unit)? = null,
    searchPlaceholder: String = "",
    onCloseSearch: (() -> Unit)? = null,
    trailingContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val resolvedEyebrowColor = if (onBanner) Color.White.copy(alpha = 0.90f) else eyebrowColor
    val resolvedTitleColor = if (onBanner) Color.White else MaterialTheme.colorScheme.onBackground
    val resolvedSubtitleColor = if (onBanner) Color.White.copy(alpha = 0.84f) else MaterialTheme.colorScheme.onSurfaceVariant
    val isSearchMode = searchExpanded && onSearchQueryChange != null

    val expandProgress by animateFloatAsState(
        targetValue = if (isSearchMode) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.84f,
            stiffness = 380f
        ),
        label = "elasticSearchDrawerProgress"
    )

    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    val keyboardController = LocalSoftwareKeyboardController.current
    LaunchedEffect(isSearchMode) {
        if (isSearchMode) {
            delay(120)
            runCatching { focusRequester.requestFocus() }
        } else {
            focusManager.clearFocus()
            keyboardController?.hide()
        }
    }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 12.dp,
                bottom = if (onBanner) 14.dp else 12.dp
            )
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (onBanner) {
                    ClassMuLogoMark(
                        size = 26.dp,
                        cornerRadius = 8.dp,
                        framed = true,
                        shadowElevation = 2.dp,
                        containerColor = Color.White
                    )
                } else {
                    ClassMuLogoMark(size = 22.dp, framed = false)
                }
                Text(
                    text = eyebrowText,
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = resolvedEyebrowColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (trailingContent != null) {
                Spacer(modifier = Modifier.width(8.dp))
                trailingContent()
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(end = if (onBanner) 86.dp else 0.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.headlineMedium,
                color = resolvedTitleColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = resolvedSubtitleColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        // Elastic Spring Search Drawer (Opsi 4) — interpolasi tinggi & transformasi mulus tanpa stutter
        if (onSearchQueryChange != null && (isSearchMode || expandProgress > 0.005f)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clipToBounds()
                    .layout { measurable, constraints ->
                        val placeable = measurable.measure(constraints)
                        val animatedHeight = (placeable.height * expandProgress)
                            .roundToInt()
                            .coerceAtLeast(0)
                        layout(placeable.width, animatedHeight) {
                            placeable.placeRelative(0, 0)
                        }
                    }
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .graphicsLayer {
                            val clamped = expandProgress.coerceIn(0f, 1f)
                            alpha = ((clamped - 0.10f) / 0.90f).coerceIn(0f, 1f)
                            translationY = -12.dp.toPx() * (1f - clamped)
                            scaleX = 0.96f + (0.04f * clamped)
                            scaleY = 0.90f + (0.10f * clamped)
                        }
                ) {
                    ClassMuSearchField(
                        query = searchQuery,
                        onQueryChange = onSearchQueryChange,
                        placeholder = searchPlaceholder,
                        onBanner = onBanner,
                        onLeadingClose = null,
                        focusRequester = focusRequester
                    )
                }
            }
        }
    }
}

/**
 * Tombol pencarian di pojok kanan header (Opsi 4):
 * Berubah mulus dari ikon bulat Search menjadi kapsul "Tutup" saat drawer pencarian terbuka.
 */
@Composable
fun HeaderSearchIconButton(
    isExpanded: Boolean,
    onClick: () -> Unit,
    onBanner: Boolean = false,
    modifier: Modifier = Modifier
) {
    val contentTint = when {
        onBanner -> MaroonPrimary
        isExpanded -> MaterialTheme.colorScheme.primary
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    Surface(
        modifier = modifier
            .height(34.dp)
            .animateContentSize(
                animationSpec = spring(
                    dampingRatio = 0.82f,
                    stiffness = 420f
                )
            )
            .clip(CircleShape)
            .clickable(onClick = onClick),
        shape = CircleShape,
        color = when {
            onBanner -> Color.White
            isExpanded -> MaterialTheme.colorScheme.primaryContainer
            else -> MaterialTheme.colorScheme.surfaceVariant
        },
        shadowElevation = if (onBanner) 2.dp else 0.dp,
        border = if (onBanner) {
            null
        } else {
            BorderStroke(
                width = 1.dp,
                color = if (isExpanded) {
                    MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                } else {
                    ClassMuTheme.colors.cardBorder
                }
            )
        }
    ) {
        AnimatedContent(
            targetState = isExpanded,
            transitionSpec = {
                (fadeIn(tween(180)) + scaleIn(tween(180), initialScale = 0.88f)) togetherWith
                    (fadeOut(tween(120)) + scaleOut(tween(120), targetScale = 0.88f))
            },
            contentAlignment = Alignment.Center,
            label = "searchPillToggle"
        ) { expanded ->
            if (expanded) {
                Row(
                    modifier = Modifier.padding(horizontal = 11.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_clear_search),
                        tint = contentTint,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = "Tutup",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = contentTint,
                        maxLines = 1
                    )
                }
            } else {
                Box(
                    modifier = Modifier.size(34.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Search,
                        contentDescription = stringResource(R.string.action_search),
                        tint = contentTint,
                        modifier = Modifier.size(17.dp)
                    )
                }
            }
        }
    }
}

/**
 * Top Bar Simetris V2 untuk halaman detail & formulir:
 * Tombol kembali kiri, judul presisi di tengah, aksi/badge opsional di kanan.
 */
@Composable
fun SymmetricTopBar(
    title: String,
    onBack: () -> Unit,
    trailingContent: (@Composable () -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val ext = ClassMuTheme.colors
    Surface(color = MaterialTheme.colorScheme.background, modifier = modifier) {
        Column(modifier = Modifier.statusBarsPadding()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .size(38.dp)
                        .clip(CircleShape)
                        .clickable(onClick = onBack),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, ext.cardBorder)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                            contentDescription = stringResource(R.string.action_back),
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(19.dp)
                        )
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(horizontal = 56.dp)
                )

                if (trailingContent != null) {
                    Box(modifier = Modifier.align(Alignment.CenterEnd)) {
                        trailingContent()
                    }
                }
            }
            HorizontalDivider(thickness = 0.5.dp, color = ext.cardBorder)
        }
    }
}

@Composable
fun classMuTonalTextFieldColors(): TextFieldColors = OutlinedTextFieldDefaults.colors(
    focusedContainerColor = MaterialTheme.colorScheme.surface,
    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
    errorContainerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.45f),
    focusedBorderColor = MaterialTheme.colorScheme.primary,
    unfocusedBorderColor = ClassMuTheme.colors.cardBorder,
    errorBorderColor = MaterialTheme.colorScheme.error,
    cursorColor = MaterialTheme.colorScheme.primary
)

@Composable
fun CategoryTag(
    category: BroadcastCategory,
    modifier: Modifier = Modifier
) {
    val ext = ClassMuTheme.colors
    val (bg, fg) = when (category) {
        BroadcastCategory.JADWAL -> ext.categoryJadwalBg to ext.categoryJadwalFg
        BroadcastCategory.TUGAS -> ext.categoryTugasBg to ext.categoryTugasFg
        BroadcastCategory.RUANGAN -> ext.categoryRuanganBg to ext.categoryRuanganFg
        BroadcastCategory.UMUM -> ext.categoryUmumBg to ext.categoryUmumFg
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = stringResource(category.labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
        )
    }
}

@Composable
fun EditedTag(modifier: Modifier = Modifier) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.5.dp, ClassMuTheme.colors.cardBorder)
    ) {
        Text(
            text = stringResource(R.string.label_edited),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun TargetClassBadge(
    kelas: String,
    modifier: Modifier = Modifier
) {
    val label = if (kelas.isBlank() || kelas.equals("ALL", ignoreCase = true)) {
        stringResource(R.string.broadcast_all_classes)
    } else {
        stringResource(R.string.broadcast_class_badge, kelas.uppercase())
    }
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.5.dp, ClassMuTheme.colors.cardBorder)
    ) {
        Text(
            text = label,
            style = MonoLabelTextStyle,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun ReactionSummaryPill(
    message: BroadcastMessage,
    modifier: Modifier = Modifier
) {
    if (message.totalReactions <= 0) return
    val topSummary = message.reactionCounts.entries
        .sortedByDescending { it.value }
        .take(3)
        .joinToString(" ") { (emoji, count) -> "$emoji $count" }
    Surface(
        modifier = modifier,
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        border = BorderStroke(0.5.dp, ClassMuTheme.colors.cardBorder)
    ) {
        Text(
            text = topSummary,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
        )
    }
}

@Composable
fun RoleBadge(
    role: UserRole,
    modifier: Modifier = Modifier
) {
    val ext = ClassMuTheme.colors
    val (bg, fg) = when (role) {
        UserRole.MAHASISWA -> ext.roleMahasiswaBg to ext.roleMahasiswaFg
        UserRole.DOSEN -> ext.roleDosenBg to ext.roleDosenFg
        UserRole.ADMIN -> ext.roleAdminBg to ext.roleAdminFg
    }

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = bg
    ) {
        Text(
            text = stringResource(role.labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp)
        )
    }
}

/**
 * Bar ringkas penanda filter aktif + tombol Reset 1-ketuk agar pengguna selalu sadar daftar sedang disaring.
 */
@Composable
fun ActiveFilterBanner(
    shownCount: Int,
    totalCount: Int,
    onReset: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(0.5.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = stringResource(R.string.filter_results_summary, shownCount, totalCount),
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onPrimaryContainer
            )
            Surface(
                modifier = Modifier
                    .clip(CircleShape)
                    .clickable(onClick = onReset),
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(13.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_reset_filter),
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }
        }
    }
}

@Composable
fun ClassMuSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    placeholder: String,
    onBanner: Boolean = false,
    onLeadingClose: (() -> Unit)? = null,
    focusRequester: FocusRequester? = null,
    modifier: Modifier = Modifier
) {
    val fieldTextColor = if (onBanner) Color(0xFF0F172A) else MaterialTheme.colorScheme.onSurface
    val fieldPlaceholderColor = if (onBanner) Color(0xFF64748B) else MaterialTheme.colorScheme.outline
    val fieldIconColor = if (onBanner) MaroonPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(14.dp),
        color = if (onBanner) Color.White else MaterialTheme.colorScheme.surfaceVariant,
        shadowElevation = if (onBanner) 2.dp else 0.dp,
        border = if (onBanner) null else BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = if (onLeadingClose != null) 6.dp else 14.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (onLeadingClose != null) {
                IconButton(
                    onClick = onLeadingClose,
                    modifier = Modifier.size(32.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Outlined.ArrowBack,
                        contentDescription = stringResource(R.string.action_back),
                        tint = fieldIconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(modifier = Modifier.width(4.dp))
            } else {
                Icon(
                    imageVector = Icons.Outlined.Search,
                    contentDescription = stringResource(R.string.action_search),
                    tint = fieldIconColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(10.dp))
            }
            Box(modifier = Modifier.weight(1f)) {
                if (query.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyMedium,
                        color = fieldPlaceholderColor,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                        color = fieldTextColor
                    ),
                    cursorBrush = SolidColor(MaroonPrimary),
                    modifier = Modifier
                        .fillMaxWidth()
                        .let { m -> if (focusRequester != null) m.focusRequester(focusRequester) else m }
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.size(28.dp)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Close,
                        contentDescription = stringResource(R.string.action_clear_search),
                        tint = fieldPlaceholderColor,
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun <T> FilterChipRow(
    items: List<T>,
    selectedItem: T,
    itemLabel: @Composable (T) -> String,
    onItemSelected: (T) -> Unit,
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(horizontal = 16.dp)
) {
    val borderColor = ClassMuTheme.colors.cardBorder
    LazyRow(
        modifier = modifier.fillMaxWidth(),
        contentPadding = contentPadding,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        items(items) { item ->
            val isSelected = item == selectedItem
            val containerColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.surface
                },
                animationSpec = tween(durationMillis = 160),
                label = "chipContainerColor"
            )
            val labelColor by animateColorAsState(
                targetValue = if (isSelected) {
                    MaterialTheme.colorScheme.onPrimary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                animationSpec = tween(durationMillis = 160),
                label = "chipLabelColor"
            )
            Surface(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .clickable { onItemSelected(item) },
                shape = RoundedCornerShape(12.dp),
                color = containerColor,
                border = if (isSelected) null else BorderStroke(1.dp, borderColor)
            ) {
                Text(
                    text = itemLabel(item),
                    style = MaterialTheme.typography.labelMedium,
                    color = labelColor,
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 7.5.dp)
                )
            }
        }
    }
}

/**
 * Wrapper scroll-aware filter bar (Opsi 2 · Parallax Fade & Shrink):
 * - Saat daftar di-scroll ke atas, filter mengecil (1.0 -> 0.93), memudar, dan bergeser halus
 *   di belakang kartu (zIndex lebih rendah) memberi efek kedalaman parallax.
 * - Saat daftar di-scroll sedikit ke bawah (quick-return) atau kembali ke atas,
 *   filter langsung bloom kembali di atas daftar (zIndex lebih tinggi) dengan spring lembut.
 */
@Composable
fun ParallaxFilterScrollScaffold(
    listState: LazyListState,
    modifier: Modifier = Modifier,
    filterContent: @Composable () -> Unit,
    listContent: @Composable (topContentPadding: Dp) -> Unit
) {
    val density = LocalDensity.current
    val bgColor = MaterialTheme.colorScheme.background
    var filterHeightPx by remember { mutableIntStateOf(0) }
    var isFilterHidden by remember { mutableStateOf(false) }
    var scrollAccumulator by remember { mutableFloatStateOf(0f) }

    val isAtTop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0 && listState.firstVisibleItemScrollOffset < 24
        }
    }
    LaunchedEffect(isAtTop) {
        if (isAtTop) {
            isFilterHidden = false
            scrollAccumulator = 0f
        }
    }

    val nestedScrollConnection = remember(density, listState) {
        val hideThresholdPx = with(density) { 26.dp.toPx() }
        val showThresholdPx = with(density) { 18.dp.toPx() }
        object : NestedScrollConnection {
            override fun onPostScroll(
                consumed: Offset,
                available: Offset,
                source: NestedScrollSource
            ): Offset {
                val dy = consumed.y
                if (dy == 0f) return Offset.Zero
                if (dy < 0f) {
                    if (scrollAccumulator > 0f) scrollAccumulator = 0f
                    scrollAccumulator += dy
                    if (scrollAccumulator <= -hideThresholdPx && !isAtTop) {
                        isFilterHidden = true
                        scrollAccumulator = 0f
                    }
                } else {
                    if (scrollAccumulator < 0f) scrollAccumulator = 0f
                    scrollAccumulator += dy
                    if (scrollAccumulator >= showThresholdPx) {
                        isFilterHidden = false
                        scrollAccumulator = 0f
                    }
                }
                return Offset.Zero
            }
        }
    }

    val collapseProgress by animateFloatAsState(
        targetValue = if (isFilterHidden) 1f else 0f,
        animationSpec = spring(
            dampingRatio = 0.86f,
            stiffness = 340f
        ),
        label = "parallaxFilterCollapse"
    )

    val showBackdrop by remember(listState) {
        derivedStateOf {
            listState.firstVisibleItemIndex > 0 || listState.firstVisibleItemScrollOffset > 12
        }
    }
    val backdropAlpha by animateFloatAsState(
        targetValue = if (showBackdrop && !isFilterHidden) 0.96f else 0f,
        animationSpec = tween(durationMillis = 180),
        label = "parallaxFilterBackdrop"
    )

    val topPaddingDp = with(density) { filterHeightPx.toDp() }.coerceAtLeast(12.dp)

    Box(
        modifier = modifier
            .fillMaxSize()
            .nestedScroll(nestedScrollConnection)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .zIndex(1f)
        ) {
            listContent(topPaddingDp)
        }

        if (!isFilterHidden || collapseProgress < 0.98f) {
            Box(
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .fillMaxWidth()
                    .zIndex(if (isFilterHidden) 0f else 2f)
                    .onSizeChanged { if (it.height > 0) filterHeightPx = it.height }
                    .graphicsLayer {
                        val p = collapseProgress.coerceIn(0f, 1f)
                        val scale = 1f - (0.07f * p)
                        scaleX = scale
                        scaleY = scale
                        alpha = (1f - (p * 1.15f)).coerceIn(0f, 1f)
                        translationY = -20.dp.toPx() * p
                    }
                    .background(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                bgColor.copy(alpha = backdropAlpha),
                                bgColor.copy(alpha = backdropAlpha),
                                Color.Transparent
                            )
                        )
                    )
            ) {
                filterContent()
            }
        }
    }
}

/**
 * Kartu Pengumuman Editorial V2:
 * Struktur 2-baris header lega (badge kategori + kelas terpisah dari nama MK),
 * transisi batas halus saat dibaca, serta tipografi seragam Outfit + Manrope.
 */
@Composable
fun BroadcastCard(
    message: BroadcastMessage,
    isUnread: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val ext = ClassMuTheme.colors
    val animatedBorderColor by animateColorAsState(
        targetValue = if (isUnread) {
            MaterialTheme.colorScheme.primary.copy(alpha = 0.65f)
        } else {
            ext.cardBorder
        },
        animationSpec = tween(durationMillis = 220),
        label = "broadcastCardBorder"
    )
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .animateContentSize(animationSpec = spring(stiffness = Spring.StiffnessMediumLow))
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (isUnread) 1.25.dp else 1.dp,
            color = animatedBorderColor
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 15.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Row 1: Category + Kelas + optional Edited | right: "Baru" badge or timestamp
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

                if (isUnread) {
                    Surface(
                        shape = RoundedCornerShape(7.dp),
                        color = MaterialTheme.colorScheme.primary
                    ) {
                        Text(
                            text = stringResource(R.string.label_new_unread),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                } else {
                    Text(
                        text = message.createdAt,
                        style = MonoSmallTextStyle,
                        color = MaterialTheme.colorScheme.outline
                    )
                }
            }

            // Row 2: Full-width spacious course name
            Text(
                text = message.namaMatkul,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = if (isUnread) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.onSurfaceVariant
                },
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            // Row 3: Bold Outfit title & snippet
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = message.judul,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = if (isUnread) FontWeight.Bold else FontWeight.SemiBold,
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
                color = ext.cardBorder.copy(alpha = 0.8f),
                modifier = Modifier.padding(top = 2.dp)
            )

            // Footer: author + attachment + reactions + timestamp (when unread) + chevron
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = message.namaDosen,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(7.dp)
                ) {
                    ReactionSummaryPill(message = message)
                    if (message.hasAttachment) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.8f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.Image,
                                    contentDescription = stringResource(R.string.label_attachment),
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

                    if (isUnread) {
                        Text(
                            text = message.createdAt,
                            style = MonoSmallTextStyle,
                            color = MaterialTheme.colorScheme.outline
                        )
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

/**
 * Memuat gambar lampiran lokal dari URI secara aman di background thread (tanpa dependensi eksternal).
 */
@Composable
fun AttachmentImagePreview(
    uriString: String,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    contentScale: ContentScale = ContentScale.Crop
) {
    val context = LocalContext.current
    val bitmapState = produceState<ImageBitmap?>(initialValue = null, key1 = uriString) {
        value = withContext(Dispatchers.IO) {
            runCatching {
                val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
                val isBase64 = uriString.startsWith("data:image/")
                val isRemote = uriString.startsWith("http://") ||
                    uriString.startsWith("https://") ||
                    uriString.startsWith("/")
                val resolvedUrl = if (uriString.startsWith("/")) {
                    val base = RetrofitApiClient.resolveBaseUrl().removeSuffix("/api/").removeSuffix("/")
                    base + uriString
                } else {
                    uriString
                }

                if (isBase64) {
                    val base64Part = uriString.substringAfter("base64,", "")
                    val bytes = android.util.Base64.decode(base64Part, android.util.Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                } else if (isRemote) {
                    val conn = (URL(resolvedUrl).openConnection() as HttpURLConnection).apply {
                        connectTimeout = 5_000
                        readTimeout = 8_000
                    }
                    val bytes = try {
                        conn.inputStream.use { it.readBytes() }
                    } finally {
                        conn.disconnect()
                    }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, bounds)
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                    var sampleSize = 1
                    while (maxDim / sampleSize > 1080) {
                        sampleSize *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size, opts)?.asImageBitmap()
                } else {
                    val uri = Uri.parse(uriString)
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, bounds)
                    }
                    val maxDim = maxOf(bounds.outWidth, bounds.outHeight).coerceAtLeast(1)
                    var sampleSize = 1
                    while (maxDim / sampleSize > 1080) {
                        sampleSize *= 2
                    }
                    val opts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
                    context.contentResolver.openInputStream(uri)?.use { stream ->
                        BitmapFactory.decodeStream(stream, null, opts)?.asImageBitmap()
                    }
                }
            }.getOrNull()
        }
    }

    val bmp = bitmapState.value
    if (bmp != null) {
        Image(
            bitmap = bmp,
            contentDescription = contentDescription,
            contentScale = contentScale,
            modifier = modifier
        )
    } else {
        Box(
            modifier = modifier.background(MaterialTheme.colorScheme.surfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Outlined.Image,
                contentDescription = contentDescription,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(32.dp)
            )
        }
    }
}

data class BottomNavItem(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val badgeCount: Int = 0
)

data class FloatingCenterAction(
    val contentDescription: String,
    val icon: ImageVector = Icons.Outlined.Add,
    val onClick: () -> Unit
)

/**
 * Floating Capsule Bottom Navigation Bar (Pilihan 2 + Sliding Pill Spring):
 * - Melayang rapi di bawah dengan bayangan halus & gradasi lembut di belakangnya
 * - Indikator kapsul aktif meluncur fisik (spring LowBouncy) antar tab
 * - Mendukung ketuk tab maupun geser (swipe) kiri-kanan pada kapsul
 * - Mendukung tombol aksi (+) bundar crimson di tengah (3-slot simetris untuk Dosen & Admin)
 */
@Composable
fun StitchBottomNavBar(
    items: List<BottomNavItem>,
    selectedIndex: Int,
    onSelect: (Int) -> Unit,
    centerAction: FloatingCenterAction? = null,
    modifier: Modifier = Modifier
) {
    val bgFadeColor = MaterialTheme.colorScheme.background
    val density = LocalDensity.current
    val haptic = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val hasCenter = centerAction != null && items.size == 2
    val slotWidth = if (hasCenter) 122.dp else 132.dp
    val centerSize = 44.dp
    val gap = if (hasCenter) 8.dp else 6.dp
    val trackWidth = if (hasCenter) {
        (slotWidth * 2) + centerSize + (gap * 2)
    } else {
        (slotWidth * items.size) + (gap * (items.size - 1).coerceAtLeast(0))
    }

    val maxOffsetDp = if (hasCenter) {
        slotWidth + gap + centerSize + gap
    } else {
        (slotWidth + gap) * (items.size - 1).coerceAtLeast(0)
    }
    val maxOffsetPx = with(density) { maxOffsetDp.toPx() }
    val maxOverscrollPx = with(density) { 15.dp.toPx() }
    val targetOffsetPx = if (hasCenter) {
        if (selectedIndex == 0) 0f else maxOffsetPx
    } else {
        with(density) { ((slotWidth + gap) * selectedIndex).toPx() }
    }

    val pillOffsetPx = remember { Animatable(targetOffsetPx) }
    val dockNudgePx = remember { Animatable(0f) }
    var isDragging by remember { mutableStateOf(false) }
    var dragDeltaTotal by remember { mutableFloatStateOf(0f) }
    var lastHapticSlot by remember { mutableIntStateOf(selectedIndex) }
    var hitWallHapticSent by remember { mutableStateOf(false) }

    val bounceSpring = remember {
        spring<Float>(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        )
    }

    LaunchedEffect(selectedIndex, targetOffsetPx) {
        if (!isDragging) {
            pillOffsetPx.animateTo(
                targetValue = targetOffsetPx,
                animationSpec = bounceSpring
            )
            dockNudgePx.animateTo(0f, animationSpec = bounceSpring)
        }
    }

    val overscrollAmount = when {
        pillOffsetPx.value < 0f -> pillOffsetPx.value
        pillOffsetPx.value > maxOffsetPx -> pillOffsetPx.value - maxOffsetPx
        else -> 0f
    }
    val overscrollFraction = if (maxOverscrollPx > 0f) {
        (abs(overscrollAmount) / maxOverscrollPx).coerceIn(0f, 1f)
    } else {
        0f
    }

    val dragPillScale by animateFloatAsState(
        targetValue = if (isDragging) 1.04f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        label = "floatingNavDragScale"
    )

    val slideProgress = if (maxOffsetPx > 0f) {
        (pillOffsetPx.value / maxOffsetPx).coerceIn(0f, 1f)
    } else {
        selectedIndex.toFloat()
    }

    val activeColor = MaterialTheme.colorScheme.onPrimaryContainer
    val inactiveColor = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.BottomCenter
    ) {
        // Subtle gradient scrim so scrolling cards fade gracefully under the floating dock
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .background(
                    Brush.verticalGradient(
                        0.0f to Color.Transparent,
                        0.55f to bgFadeColor.copy(alpha = 0.88f),
                        1.0f to bgFadeColor
                    )
                )
        )

        Surface(
            modifier = Modifier
                .navigationBarsPadding()
                .padding(horizontal = 16.dp, vertical = 14.dp)
                .graphicsLayer {
                    translationX = dockNudgePx.value
                }
                .pointerInput(selectedIndex, maxOffsetPx, items.size) {
                    detectHorizontalDragGestures(
                        onDragStart = {
                            isDragging = true
                            dragDeltaTotal = 0f
                            lastHapticSlot = selectedIndex
                            hitWallHapticSent = false
                        },
                        onHorizontalDrag = { change, dragAmount ->
                            change.consume()
                            dragDeltaTotal += dragAmount
                            val current = pillOffsetPx.value
                            val pushingPastLeft = current <= 0f && dragAmount < 0f
                            val pushingPastRight = current >= maxOffsetPx && dragAmount > 0f
                            val dampedDelta = if (pushingPastLeft || pushingPastRight) {
                                dragAmount * 0.28f
                            } else {
                                dragAmount
                            }
                            val nextPx = (current + dampedDelta).coerceIn(
                                -maxOverscrollPx,
                                maxOffsetPx + maxOverscrollPx
                            )
                            val over = when {
                                nextPx < 0f -> nextPx
                                nextPx > maxOffsetPx -> nextPx - maxOffsetPx
                                else -> 0f
                            }
                            scope.launch {
                                pillOffsetPx.snapTo(nextPx)
                                dockNudgePx.snapTo(over * 0.55f)
                            }
                            if (abs(over) > maxOverscrollPx * 0.35f && !hitWallHapticSent) {
                                hitWallHapticSent = true
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            } else if (over == 0f) {
                                hitWallHapticSent = false
                            }
                            val hoveredSlot = if (nextPx >= maxOffsetPx * 0.5f) items.lastIndex else 0
                            if (hoveredSlot != lastHapticSlot) {
                                lastHapticSlot = hoveredSlot
                                haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                            }
                        },
                        onDragEnd = {
                            isDragging = false
                            val flickThreshold = 28f
                            val nextSlot = when {
                                dragDeltaTotal > flickThreshold && selectedIndex < items.lastIndex -> selectedIndex + 1
                                dragDeltaTotal < -flickThreshold && selectedIndex > 0 -> selectedIndex - 1
                                pillOffsetPx.value >= maxOffsetPx * 0.5f -> items.lastIndex
                                else -> 0
                            }
                            if (nextSlot != selectedIndex) {
                                onSelect(nextSlot)
                            }
                            val snapPx = if (nextSlot == 0) 0f else maxOffsetPx
                            scope.launch {
                                launch {
                                    pillOffsetPx.animateTo(
                                        targetValue = snapPx,
                                        animationSpec = bounceSpring
                                    )
                                }
                                launch {
                                    dockNudgePx.animateTo(
                                        targetValue = 0f,
                                        animationSpec = bounceSpring
                                    )
                                }
                            }
                        },
                        onDragCancel = {
                            isDragging = false
                            scope.launch {
                                launch {
                                    pillOffsetPx.animateTo(
                                        targetValue = targetOffsetPx,
                                        animationSpec = bounceSpring
                                    )
                                }
                                launch {
                                    dockNudgePx.animateTo(
                                        targetValue = 0f,
                                        animationSpec = bounceSpring
                                    )
                                }
                            }
                        }
                    )
                },
            shape = CircleShape,
            color = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f),
            border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder),
            shadowElevation = 10.dp
        ) {
            Box(
                modifier = Modifier
                    .padding(6.dp)
                    .width(trackWidth)
                    .height(46.dp)
            ) {
                // Interactive live-draggable sliding active pill with rubber-band wall squash & bounce
                val pillClampedVisualPx = pillOffsetPx.value.coerceIn(
                    -with(density) { 4.dp.toPx() },
                    maxOffsetPx + with(density) { 4.dp.toPx() }
                )
                Surface(
                    modifier = Modifier
                        .offset { IntOffset(pillClampedVisualPx.roundToInt(), 0) }
                        .width(slotWidth)
                        .fillMaxHeight()
                        .graphicsLayer {
                            // Subtle rubber-band squash when hitting left/right edge
                            scaleX = dragPillScale * (1f - overscrollFraction * 0.08f)
                            scaleY = dragPillScale * (1f + overscrollFraction * 0.05f)
                        }
                        .zIndex(0f),
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primaryContainer,
                    border = if (isDragging || overscrollFraction > 0.05f) {
                        BorderStroke(
                            width = 1.dp,
                            color = MaterialTheme.colorScheme.primary.copy(
                                alpha = (0.24f + overscrollFraction * 0.28f).coerceAtMost(0.52f)
                            )
                        )
                    } else {
                        null
                    }
                ) {}

                // Tab slots + optional center circular (+) button
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .fillMaxHeight()
                        .zIndex(1f),
                    horizontalArrangement = Arrangement.spacedBy(gap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    items.forEachIndexed { index, item ->
                        val tabFraction = if (index == 0) 1f - slideProgress else slideProgress
                        val visuallyActive = tabFraction >= 0.5f
                        val contentColor = lerp(inactiveColor, activeColor, tabFraction)
                        val iconScale = 1f + (0.09f * tabFraction)

                        Box(
                            modifier = Modifier
                                .width(slotWidth)
                                .fillMaxHeight()
                                .clip(CircleShape)
                                .clickable(
                                    interactionSource = remember { MutableInteractionSource() },
                                    indication = null,
                                    onClick = {
                                        if (index != selectedIndex) {
                                            haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                            onSelect(index)
                                        }
                                    }
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = if (visuallyActive) item.selectedIcon else item.unselectedIcon,
                                    contentDescription = item.label,
                                    tint = contentColor,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .graphicsLayer {
                                            scaleX = iconScale
                                            scaleY = iconScale
                                        }
                                )
                                Text(
                                    text = item.label,
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = if (visuallyActive) FontWeight.Bold else FontWeight.Medium,
                                    color = contentColor,
                                    maxLines = 1
                                )
                                if (item.badgeCount > 0) {
                                    Surface(
                                        shape = CircleShape,
                                        color = MaterialTheme.colorScheme.primary
                                    ) {
                                        Text(
                                            text = if (item.badgeCount > 99) "99+" else item.badgeCount.toString(),
                                            style = MonoLabelTextStyle,
                                            color = MaterialTheme.colorScheme.onPrimary,
                                            modifier = Modifier.padding(horizontal = 5.5.dp, vertical = 1.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (hasCenter && index == 0) {
                            Surface(
                                modifier = Modifier
                                    .size(centerSize)
                                    .zIndex(2f)
                                    .clip(CircleShape)
                                    .clickable(onClick = centerAction!!.onClick),
                                shape = CircleShape,
                                color = MaroonPrimary,
                                shadowElevation = 4.dp
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = centerAction.icon,
                                        contentDescription = centerAction.contentDescription,
                                        tint = Color.White,
                                        modifier = Modifier.size(22.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun InitialsAvatar(
    name: String,
    containerColor: Color,
    contentColor: Color,
    size: Dp = 44.dp,
    modifier: Modifier = Modifier
) {
    val initials = name
        .replace(Regex("^(Ir\\.|Dr\\.|Prof\\.)\\s*"), "")
        .trim()
        .split(Regex("\\s+"))
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifEmpty { "U" }

    Surface(
        modifier = modifier.size(size),
        shape = CircleShape,
        color = containerColor
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = initials,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = contentColor
            )
        }
    }
}

@Composable
fun EmptyStateView(
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 34.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                modifier = Modifier.size(48.dp),
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Outlined.Campaign,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            if (actionLabel != null && onAction != null) {
                Spacer(modifier = Modifier.height(4.dp))
                OutlinedButton(
                    onClick = onAction,
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, ClassMuTheme.colors.cardBorder)
                ) {
                    Icon(
                        imageVector = Icons.Outlined.RestartAlt,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = actionLabel,
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

/**
 * Banner pemberitahuan status offline minimalis (adaptif terang & gelap).
 */
@Composable
fun OfflineStatusBanner(modifier: Modifier = Modifier) {
    val ext = ClassMuTheme.colors
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        shape = RoundedCornerShape(12.dp),
        color = ext.warningBg,
        border = BorderStroke(0.5.dp, ext.warningDot.copy(alpha = 0.35f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Outlined.CloudOff,
                contentDescription = null,
                tint = ext.warningFg,
                modifier = Modifier.size(17.dp)
            )
            Text(
                text = stringResource(R.string.offline_banner_message),
                style = MaterialTheme.typography.bodySmall,
                color = ext.warningFg
            )
        }
    }
}
