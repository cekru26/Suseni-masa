package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Immutable
data class MeatCuringColors(
    val background: Color,
    val card: Color,
    val text: Color,
    val muted: Color,
    val accent: Color,
    val accentGradientEnd: Color,
    val progressFill: Color,
    val line: Color,
    val ok: Color
)

private val LightMeatCuringColors = MeatCuringColors(
    background = LightBackground,
    card = LightCard,
    text = LightText,
    muted = LightMuted,
    accent = LightAccent,
    accentGradientEnd = LightAccentDark,
    progressFill = LightAccent2,
    line = LightLine,
    ok = LightOk
)

private val DarkMeatCuringColors = MeatCuringColors(
    background = DarkBackground,
    card = DarkCard,
    text = DarkText,
    muted = DarkMuted,
    accent = DarkAccent,
    accentGradientEnd = DarkAccentDark,
    progressFill = DarkAccent2,
    line = DarkLine,
    ok = DarkOk
)

val LocalMeatCuringColors = staticCompositionLocalOf { LightMeatCuringColors }

private val LightColorScheme = lightColorScheme(
    primary = LightAccent,
    onPrimary = Color.White,
    secondary = LightAccent2,
    onSecondary = LightText,
    background = LightBackground,
    onBackground = LightText,
    surface = LightCard,
    onSurface = LightText,
    surfaceVariant = LightBackground,
    onSurfaceVariant = LightMuted,
    outline = LightLine
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkAccent,
    onPrimary = Color.White,
    secondary = DarkAccent2,
    onSecondary = DarkText,
    background = DarkBackground,
    onBackground = DarkText,
    surface = DarkCard,
    onSurface = DarkText,
    surfaceVariant = DarkBackground,
    onSurfaceVariant = DarkMuted,
    outline = DarkLine
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(20.dp)
)

@Composable
fun SuseniMasaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val customColors = if (darkTheme) DarkMeatCuringColors else LightMeatCuringColors

    CompositionLocalProvider(LocalMeatCuringColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
