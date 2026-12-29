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
    categoryJadwalBg = PineSoft,
    categoryJadwalFg = PineOnSoft,
    categoryTugasBg = WarningAmberBg,
    categoryTugasFg = WarningAmberOnBg,
    categoryRuanganBg = OxfordSoft,
    categoryRuanganFg = OxfordOnSoft,
    categoryUmumBg = SurfaceSubtle,
    categoryUmumFg = InkSecondary,
    roleMahasiswaBg = PineSoft,
    roleMahasiswaFg = PineOnSoft,
    roleDosenBg = OxfordSoft,
    roleDosenFg = OxfordOnSoft,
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
    categoryJadwalBg = DarkPineContainer,
    categoryJadwalFg = DarkPineOnContainer,
    categoryTugasBg = DarkWarningBg,
    categoryTugasFg = DarkWarningOnBg,
    categoryRuanganBg = DarkOxfordContainer,
    categoryRuanganFg = DarkOxfordOnContainer,
    categoryUmumBg = DarkSurfaceSubtle,
    categoryUmumFg = DarkInkSecondary,
    roleMahasiswaBg = DarkPineContainer,
    roleMahasiswaFg = DarkPineOnContainer,
    roleDosenBg = DarkOxfordContainer,
    roleDosenFg = DarkOxfordOnContainer,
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
        primary = OxfordPrimary,
        onPrimary = Color.White,
        primaryContainer = OxfordSoft,
        onPrimaryContainer = OxfordOnSoft,
        secondary = PinePrimary,
        onSecondary = Color.White,
        secondaryContainer = PineSoft,
        onSecondaryContainer = PineOnSoft,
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
        onPrimary = Color(0xFFFBFBF9),
        primaryContainer = SlateAdminSoft,
        onPrimaryContainer = SlateAdminOnSoft,
        secondary = PinePrimary,
        onSecondary = Color.White,
        secondaryContainer = PineSoft,
        onSecondaryContainer = PineOnSoft,
        tertiary = OxfordPrimary,
        onTertiary = Color.White,
        tertiaryContainer = OxfordSoft,
        onTertiaryContainer = OxfordOnSoft,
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
        primary = PinePrimary,
        onPrimary = Color.White,
        primaryContainer = PineSoft,
        onPrimaryContainer = PineOnSoft,
        secondary = OxfordPrimary,
        onSecondary = Color.White,
        secondaryContainer = OxfordSoft,
        onSecondaryContainer = OxfordOnSoft,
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
        primary = DarkOxfordPrimary,
        onPrimary = DarkOxfordOnPrimary,
        primaryContainer = DarkOxfordContainer,
        onPrimaryContainer = DarkOxfordOnContainer,
        secondary = DarkPinePrimary,
        onSecondary = DarkPineOnPrimary,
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
        secondary = DarkPinePrimary,
        onSecondary = DarkPineOnPrimary,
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
        primary = DarkPinePrimary,
        onPrimary = DarkPineOnPrimary,
        primaryContainer = DarkPineContainer,
        onPrimaryContainer = DarkPineOnContainer,
        secondary = DarkOxfordPrimary,
        onSecondary = DarkOxfordOnPrimary,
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
