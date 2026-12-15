package com.example.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.text.font.FontFamily
import androidx.core.view.WindowCompat

val LocalDeeniPalette = staticCompositionLocalOf { PresetAppPalettes.defaultEmerald }

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    palette: AppColorPalette = PresetAppPalettes.defaultEmerald,
    fontFamily: FontFamily = FontFamily.Default,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    // Keep reactive color tokens synchronized so every screen reflects custom colors live
    applyPaletteToReactiveTheme(palette)

    val primaryColor = Color(palette.primaryHex)
    val accentColor = Color(palette.accentHex)
    val bgColor = Color(palette.backgroundHex)
    val surfaceColor = Color(palette.surfaceHex)
    val cardColor = Color(palette.cardHex)
    val textPrimaryColor = Color(palette.textPrimaryHex)
    val borderColor = primaryColor.copy(alpha = 0.35f)
    val onPrimaryColor = if (primaryColor.luminance() > 0.5f) Color.Black else Color.White
    val onAccentColor = if (accentColor.luminance() > 0.5f) Color.Black else Color.White

    val isPaletteLightBg = bgColor.luminance() > 0.5f
    val effectiveDark = darkTheme && !isPaletteLightBg

    val colorScheme = if (effectiveDark) {
        darkColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = cardColor,
            onPrimaryContainer = primaryColor.copy(
                red = (primaryColor.red + 0.14f).coerceAtMost(1f),
                green = (primaryColor.green + 0.14f).coerceAtMost(1f),
                blue = (primaryColor.blue + 0.14f).coerceAtMost(1f)
            ),
            secondary = accentColor,
            onSecondary = onAccentColor,
            secondaryContainer = borderColor,
            onSecondaryContainer = accentColor,
            tertiary = accentColor,
            background = bgColor,
            onBackground = textPrimaryColor,
            surface = surfaceColor,
            onSurface = textPrimaryColor,
            surfaceVariant = cardColor,
            onSurfaceVariant = TextSecondaryDark,
            outline = borderColor
        )
    } else {
        val lightBg = if (isPaletteLightBg) bgColor else EmeraldBackgroundLight
        val lightSurface = if (isPaletteLightBg && surfaceColor.luminance() > 0.5f) surfaceColor else EmeraldSurfaceLight
        val lightCard = if (isPaletteLightBg && cardColor.luminance() > 0.5f) cardColor else EmeraldBorderLight
        val lightOnBg = if (isPaletteLightBg) textPrimaryColor else TextPrimaryLight
        lightColorScheme(
            primary = primaryColor,
            onPrimary = onPrimaryColor,
            primaryContainer = primaryColor.copy(alpha = 0.15f),
            onPrimaryContainer = primaryColor,
            secondary = accentColor,
            onSecondary = onAccentColor,
            secondaryContainer = accentColor.copy(alpha = 0.15f),
            onSecondaryContainer = lightOnBg,
            tertiary = primaryColor,
            background = lightBg,
            onBackground = lightOnBg,
            surface = lightSurface,
            onSurface = lightOnBg,
            surfaceVariant = lightCard,
            onSurfaceVariant = TextSecondaryLight,
            outline = primaryColor.copy(alpha = 0.35f)
        )
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = colorScheme.background.toArgb()
                window.navigationBarColor = colorScheme.background.toArgb()
                WindowCompat.getInsetsController(window, view).apply {
                    isAppearanceLightStatusBars = !effectiveDark
                    isAppearanceLightNavigationBars = !effectiveDark
                }
            }
        }
    }

    CompositionLocalProvider(LocalDeeniPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = buildDeeniTypography(fontFamily),
            content = content
        )
    }
}
