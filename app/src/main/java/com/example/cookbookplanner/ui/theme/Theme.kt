package com.example.cookbookplanner.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val BurgundyBlackColorScheme = darkColorScheme(
    primary = Burgundy40,
    onPrimary = WhitePure,
    primaryContainer = Burgundy20,
    onPrimaryContainer = Burgundy90,

    secondary = Gold,
    onSecondary = BlackRich,
    secondaryContainer = BlackElevated,
    onSecondaryContainer = GoldSoft,

    tertiary = GoldSoft,
    onTertiary = BlackRich,

    background = BlackRich,
    onBackground = WhiteSoft,

    surface = BlackSurface,
    onSurface = WhiteSoft,

    surfaceVariant = BlackCard,
    onSurfaceVariant = WhiteMuted,

    error = ErrorColor,
    onError = WhitePure,

    outline = WhiteFaint,
    outlineVariant = BlackElevated
)

@Composable
fun CookBookPlannerTheme(content: @Composable () -> Unit) {
    val colorScheme = BurgundyBlackColorScheme
    val view = LocalView.current

    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BlackRich.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}