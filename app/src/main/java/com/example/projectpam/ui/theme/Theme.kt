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

private val LightColorScheme = lightColorScheme(
    primary = EmeraldPrimary,
    onPrimary = Color.White,
    primaryContainer = EmeraldSoft,
    onPrimaryContainer = EmeraldPrimary,
    secondary = EmeraldMuted,
    onSecondary = Color.White,
    secondaryContainer = SurfaceSubtle,
    onSecondaryContainer = InkPrimary,
    tertiary = InfoAmber,
    onTertiary = Color.White,
    tertiaryContainer = InfoAmberBg,
    onTertiaryContainer = InfoAmber,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = CardSurface,
    onSurface = InkPrimary,
    surfaceVariant = SurfaceSubtle,
    onSurfaceVariant = InkSecondary,
    outline = BorderStrong,
    outlineVariant = BorderHairline,
    error = UrgentRed,
    onError = Color.White,
    errorContainer = UrgentRedBg,
    onErrorContainer = UrgentRed
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkPrimary,
    onPrimary = DarkOnPrimary,
    primaryContainer = Color(0xFF173D28),
    onPrimaryContainer = DarkPrimary,
    secondary = Color(0xFF93C5AA),
    onSecondary = DarkOnPrimary,
    secondaryContainer = DarkSurfaceSubtle,
    onSecondaryContainer = DarkInkPrimary,
    tertiary = Color(0xFFFBBF24),
    onTertiary = Color(0xFF2D1B00),
    background = DarkBackground,
    onBackground = DarkInkPrimary,
    surface = DarkSurface,
    onSurface = DarkInkPrimary,
    surfaceVariant = DarkSurfaceSubtle,
    onSurfaceVariant = DarkInkSecondary,
    outline = Color(0xFF3E4D44),
    outlineVariant = DarkBorder,
    error = Color(0xFFF87171),
    onError = Color(0xFF3B0909),
    errorContainer = Color(0xFF4C1414),
    onErrorContainer = Color(0xFFFECACA)
)

@Composable
fun ProjectPAMTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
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
