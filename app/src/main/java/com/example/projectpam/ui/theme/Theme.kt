package com.example.projectpam.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.projectpam.domain.model.UserRole

private fun lightSchemeFor(role: UserRole?) = when (role) {
    UserRole.DOSEN -> lightColorScheme(
        primary = TealPrimary,
        onPrimary = Color.White,
        primaryContainer = TealSoft,
        onPrimaryContainer = TealPrimary,
        secondary = TealMuted,
        onSecondary = Color.White,
        secondaryContainer = SurfaceSubtle,
        onSecondaryContainer = InkPrimary,
        tertiary = CategoryTugasFg,
        onTertiary = Color.White,
        tertiaryContainer = CategoryTugasBg,
        onTertiaryContainer = CategoryTugasFg,
        background = PaperBackground,
        onBackground = InkPrimary,
        surface = CardSurface,
        onSurface = InkPrimary,
        surfaceVariant = SurfaceSubtle,
        onSurfaceVariant = InkSecondary,
        outline = BorderStrong,
        outlineVariant = BorderHairline,
        error = ErrorRed,
        onError = Color.White,
        errorContainer = ErrorRedBg,
        onErrorContainer = ErrorRed
    )

    UserRole.ADMIN -> lightColorScheme(
        primary = SlateAdminPrimary,
        onPrimary = Color.White,
        primaryContainer = SlateAdminSoft,
        onPrimaryContainer = SlateAdminPrimary,
        secondary = SlateAdminMuted,
        onSecondary = Color.White,
        secondaryContainer = SurfaceSubtle,
        onSecondaryContainer = InkPrimary,
        tertiary = NavyPrimary,
        onTertiary = Color.White,
        tertiaryContainer = NavySoft,
        onTertiaryContainer = NavyPrimary,
        background = PaperBackground,
        onBackground = InkPrimary,
        surface = CardSurface,
        onSurface = InkPrimary,
        surfaceVariant = SurfaceSubtle,
        onSurfaceVariant = InkSecondary,
        outline = BorderStrong,
        outlineVariant = BorderHairline,
        error = ErrorRed,
        onError = Color.White,
        errorContainer = ErrorRedBg,
        onErrorContainer = ErrorRed
    )

    UserRole.MAHASISWA, null -> lightColorScheme(
        primary = NavyPrimary,
        onPrimary = Color.White,
        primaryContainer = NavySoft,
        onPrimaryContainer = NavyPrimary,
        secondary = NavyMuted,
        onSecondary = Color.White,
        secondaryContainer = SurfaceSubtle,
        onSecondaryContainer = InkPrimary,
        tertiary = CategoryTugasFg,
        onTertiary = Color.White,
        tertiaryContainer = CategoryTugasBg,
        onTertiaryContainer = CategoryTugasFg,
        background = PaperBackground,
        onBackground = InkPrimary,
        surface = CardSurface,
        onSurface = InkPrimary,
        surfaceVariant = SurfaceSubtle,
        onSurfaceVariant = InkSecondary,
        outline = BorderStrong,
        outlineVariant = BorderHairline,
        error = ErrorRed,
        onError = Color.White,
        errorContainer = ErrorRedBg,
        onErrorContainer = ErrorRed
    )
}

private fun darkSchemeFor(role: UserRole?) = when (role) {
    UserRole.DOSEN -> darkColorScheme(
        primary = DarkTealPrimary,
        onPrimary = DarkOnPrimary,
        primaryContainer = Color(0xFF134E4A),
        onPrimaryContainer = DarkTealPrimary,
        secondary = Color(0xFF99F6E4),
        onSecondary = DarkOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = Color(0xFF475569),
        outlineVariant = DarkBorder,
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFECACA)
    )

    UserRole.ADMIN -> darkColorScheme(
        primary = DarkSlatePrimary,
        onPrimary = DarkOnPrimary,
        primaryContainer = Color(0xFF334155),
        onPrimaryContainer = DarkSlatePrimary,
        secondary = Color(0xFF94A3B8),
        onSecondary = DarkOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = Color(0xFF475569),
        outlineVariant = DarkBorder,
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFECACA)
    )

    UserRole.MAHASISWA, null -> darkColorScheme(
        primary = DarkNavyPrimary,
        onPrimary = DarkOnPrimary,
        primaryContainer = Color(0xFF1E3A8A),
        onPrimaryContainer = DarkNavyPrimary,
        secondary = Color(0xFFBFDBFE),
        onSecondary = DarkOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = Color(0xFF475569),
        outlineVariant = DarkBorder,
        error = Color(0xFFF87171),
        onError = Color(0xFF450A0A),
        errorContainer = Color(0xFF7F1D1D),
        onErrorContainer = Color(0xFFFECACA)
    )
}

@Composable
fun ProjectPAMTheme(
    activeRole: UserRole? = null,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) darkSchemeFor(activeRole) else lightSchemeFor(activeRole)
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
