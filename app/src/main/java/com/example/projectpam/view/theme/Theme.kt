package com.example.projectpam.view.theme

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
import com.example.projectpam.model.domain.UserRole

private fun lightSchemeFor(role: UserRole?) = when (role) {
    UserRole.DOSEN -> lightColorScheme(
        primary = TealPrimary,
        onPrimary = Color.White,
        primaryContainer = TealSoft,
        onPrimaryContainer = TealOnSoft,
        secondary = NavyPrimary,
        onSecondary = Color.White,
        secondaryContainer = NavySoft,
        onSecondaryContainer = NavyOnSoft,
        tertiary = SlateAdminPrimary,
        onTertiary = Color.White,
        tertiaryContainer = SlateAdminSoft,
        onTertiaryContainer = SlateAdminOnSoft,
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
        onErrorContainer = ErrorRedOnBg
    )

    UserRole.ADMIN -> lightColorScheme(
        primary = SlateAdminPrimary,
        onPrimary = Color.White,
        primaryContainer = SlateAdminSoft,
        onPrimaryContainer = SlateAdminOnSoft,
        secondary = TealPrimary,
        onSecondary = Color.White,
        secondaryContainer = TealSoft,
        onSecondaryContainer = TealOnSoft,
        tertiary = NavyPrimary,
        onTertiary = Color.White,
        tertiaryContainer = NavySoft,
        onTertiaryContainer = NavyOnSoft,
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
        onErrorContainer = ErrorRedOnBg
    )

    UserRole.MAHASISWA, null -> lightColorScheme(
        primary = NavyPrimary,
        onPrimary = Color.White,
        primaryContainer = NavySoft,
        onPrimaryContainer = NavyOnSoft,
        secondary = TealPrimary,
        onSecondary = Color.White,
        secondaryContainer = TealSoft,
        onSecondaryContainer = TealOnSoft,
        tertiary = SlateAdminPrimary,
        onTertiary = Color.White,
        tertiaryContainer = SlateAdminSoft,
        onTertiaryContainer = SlateAdminOnSoft,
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
        onErrorContainer = ErrorRedOnBg
    )
}

private fun darkSchemeFor(role: UserRole?) = when (role) {
    UserRole.DOSEN -> darkColorScheme(
        primary = DarkTealPrimary,
        onPrimary = DarkOnPrimary,
        primaryContainer = Color(0xFF134E4A),
        onPrimaryContainer = DarkTealPrimary,
        secondary = DarkNavyPrimary,
        onSecondary = DarkOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = Color(0xFF64748B),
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
        secondary = DarkTealPrimary,
        onSecondary = DarkOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = Color(0xFF64748B),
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
        secondary = DarkTealPrimary,
        onSecondary = DarkOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = Color(0xFF64748B),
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
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !darkTheme
                controller.isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
