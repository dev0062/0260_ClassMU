package com.example.projectpam.view.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.projectpam.model.domain.AppThemeMode
import com.example.projectpam.model.domain.UserRole

@Immutable
data class ClassMuExtendedColors(
    val isDark: Boolean,
    val cardBorder: Color,
    val successBg: Color,
    val successFg: Color,
    val successDot: Color,
    val warningBg: Color,
    val warningFg: Color,
    val warningDot: Color,
    val categoryJadwalBg: Color,
    val categoryJadwalFg: Color,
    val categoryTugasBg: Color,
    val categoryTugasFg: Color,
    val categoryRuanganBg: Color,
    val categoryRuanganFg: Color,
    val categoryUmumBg: Color,
    val categoryUmumFg: Color,
    val roleMahasiswaBg: Color,
    val roleMahasiswaFg: Color,
    val roleDosenBg: Color,
    val roleDosenFg: Color,
    val roleAdminBg: Color,
    val roleAdminFg: Color
)

private val LightExtendedColors = ClassMuExtendedColors(
    isDark = false,
    cardBorder = BorderHairline,
    successBg = SuccessGreenBg,
    successFg = SuccessGreenOnBg,
    successDot = SuccessGreen,
    warningBg = WarningAmberBg,
    warningFg = WarningAmberOnBg,
    warningDot = WarningAmber,
    categoryJadwalBg = RoseJadwalBg,
    categoryJadwalFg = RoseJadwalFg,
    categoryTugasBg = WarningAmberBg,
    categoryTugasFg = WarningAmberOnBg,
    categoryRuanganBg = SkyRuanganBg,
    categoryRuanganFg = SkyRuanganFg,
    categoryUmumBg = SlateAdminSoft,
    categoryUmumFg = InkSecondary,
    roleMahasiswaBg = MaroonSoft,
    roleMahasiswaFg = MaroonOnSoft,
    roleDosenBg = DosenSlateSoft,
    roleDosenFg = DosenSlateOnSoft,
    roleAdminBg = SlateAdminSoft,
    roleAdminFg = SlateAdminOnSoft
)

private val DarkExtendedColors = ClassMuExtendedColors(
    isDark = true,
    cardBorder = DarkBorder,
    successBg = DarkSuccessBg,
    successFg = DarkSuccessOnBg,
    successDot = DarkSuccessDot,
    warningBg = DarkWarningBg,
    warningFg = DarkWarningOnBg,
    warningDot = DarkWarningDot,
    categoryJadwalBg = DarkMaroonContainer,
    categoryJadwalFg = DarkMaroonOnContainer,
    categoryTugasBg = DarkWarningBg,
    categoryTugasFg = DarkWarningOnBg,
    categoryRuanganBg = DarkSkyRuanganBg,
    categoryRuanganFg = DarkSkyRuanganFg,
    categoryUmumBg = DarkSurfaceSubtle,
    categoryUmumFg = DarkInkSecondary,
    roleMahasiswaBg = DarkMaroonContainer,
    roleMahasiswaFg = DarkMaroonOnContainer,
    roleDosenBg = DarkDosenContainer,
    roleDosenFg = DarkDosenOnContainer,
    roleAdminBg = DarkAdminContainer,
    roleAdminFg = DarkAdminOnContainer
)

private val LocalClassMuExtendedColors = staticCompositionLocalOf { LightExtendedColors }

object ClassMuTheme {
    val colors: ClassMuExtendedColors
        @Composable
        @ReadOnlyComposable
        get() = LocalClassMuExtendedColors.current
}

private fun lightSchemeFor(role: UserRole?) = when (role) {
    UserRole.DOSEN -> lightColorScheme(
        primary = DosenSlatePrimary,
        onPrimary = Color.White,
        primaryContainer = DosenSlateSoft,
        onPrimaryContainer = DosenSlateOnSoft,
        secondary = MaroonPrimary,
        onSecondary = Color.White,
        secondaryContainer = MaroonSoft,
        onSecondaryContainer = MaroonOnSoft,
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
        secondary = MaroonPrimary,
        onSecondary = Color.White,
        secondaryContainer = MaroonSoft,
        onSecondaryContainer = MaroonOnSoft,
        tertiary = DosenSlatePrimary,
        onTertiary = Color.White,
        tertiaryContainer = DosenSlateSoft,
        onTertiaryContainer = DosenSlateOnSoft,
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
        primary = MaroonPrimary,
        onPrimary = Color.White,
        primaryContainer = MaroonSoft,
        onPrimaryContainer = MaroonOnSoft,
        secondary = DosenSlatePrimary,
        onSecondary = Color.White,
        secondaryContainer = DosenSlateSoft,
        onSecondaryContainer = DosenSlateOnSoft,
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
        primary = DarkDosenPrimary,
        onPrimary = DarkDosenOnPrimary,
        primaryContainer = DarkDosenContainer,
        onPrimaryContainer = DarkDosenOnContainer,
        secondary = DarkMaroonPrimary,
        onSecondary = DarkMaroonOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = DarkInkMuted,
        outlineVariant = DarkBorder,
        error = DarkErrorRed,
        onError = DarkErrorOn,
        errorContainer = DarkErrorBg,
        onErrorContainer = DarkErrorOnBg
    )

    UserRole.ADMIN -> darkColorScheme(
        primary = DarkAdminPrimary,
        onPrimary = DarkAdminOnPrimary,
        primaryContainer = DarkAdminContainer,
        onPrimaryContainer = DarkAdminOnContainer,
        secondary = DarkMaroonPrimary,
        onSecondary = DarkMaroonOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = DarkInkMuted,
        outlineVariant = DarkBorder,
        error = DarkErrorRed,
        onError = DarkErrorOn,
        errorContainer = DarkErrorBg,
        onErrorContainer = DarkErrorOnBg
    )

    UserRole.MAHASISWA, null -> darkColorScheme(
        primary = DarkMaroonPrimary,
        onPrimary = DarkMaroonOnPrimary,
        primaryContainer = DarkMaroonContainer,
        onPrimaryContainer = DarkMaroonOnContainer,
        secondary = DarkDosenPrimary,
        onSecondary = DarkDosenOnPrimary,
        secondaryContainer = DarkSurfaceSubtle,
        onSecondaryContainer = DarkInkPrimary,
        background = DarkBackground,
        onBackground = DarkInkPrimary,
        surface = DarkSurface,
        onSurface = DarkInkPrimary,
        surfaceVariant = DarkSurfaceSubtle,
        onSurfaceVariant = DarkInkSecondary,
        outline = DarkInkMuted,
        outlineVariant = DarkBorder,
        error = DarkErrorRed,
        onError = DarkErrorOn,
        errorContainer = DarkErrorBg,
        onErrorContainer = DarkErrorOnBg
    )
}

@Composable
fun ProjectPAMTheme(
    activeRole: UserRole? = null,
    themeMode: AppThemeMode = AppThemeMode.SYSTEM,
    darkTheme: Boolean? = null,
    content: @Composable () -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useDark = darkTheme ?: when (themeMode) {
        AppThemeMode.SYSTEM -> systemDark
        AppThemeMode.LIGHT -> false
        AppThemeMode.DARK -> true
    }

    val colorScheme = if (useDark) darkSchemeFor(activeRole) else lightSchemeFor(activeRole)
    val extendedColors = if (useDark) DarkExtendedColors else LightExtendedColors

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                val controller = WindowCompat.getInsetsController(window, view)
                controller.isAppearanceLightStatusBars = !useDark
                controller.isAppearanceLightNavigationBars = !useDark
            }
        }
    }

    CompositionLocalProvider(LocalClassMuExtendedColors provides extendedColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}
