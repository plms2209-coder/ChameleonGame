package com.chameleon.game.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ChameleonDarkScheme = darkColorScheme(
    primary = ChameleonGreen,
    onPrimary = TextLight,
    secondary = AccentGold,
    onSecondary = TextLight,
    tertiary = AccentRed,
    onTertiary = TextLight,
    background = BackgroundDark,
    onBackground = TextLight,
    surface = SurfaceDark,
    onSurface = TextLight,
    surfaceVariant = SurfaceDarkElevated,
    onSurfaceVariant = TextLight
)

private val ChameleonLightScheme = lightColorScheme(
    primary = ChameleonGreenDark,
    onPrimary = Color.White,
    secondary = AccentGold,
    onSecondary = TextDark,
    tertiary = AccentRed,
    onTertiary = Color.White,
    background = BackgroundLight,
    onBackground = TextDark,
    surface = SurfaceLight,
    onSurface = TextDark,
    surfaceVariant = SurfaceLightElevated,
    onSurfaceVariant = TextDark
)

/**
 * Tema do app. Alterna entre paleta clara e escura conforme a
 * preferência salva pelo usuário (padrão: escuro).
 */
@Composable
fun ChameleonGameTheme(darkTheme: Boolean = true, content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = if (darkTheme) ChameleonDarkScheme else ChameleonLightScheme,
        typography = Typography,
        content = content
    )
}
