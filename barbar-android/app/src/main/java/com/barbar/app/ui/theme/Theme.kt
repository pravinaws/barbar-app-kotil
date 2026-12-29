package com.barbar.app.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Primary Brand Palette: Deep Navy & Warm Gold
val BarbarNavy = Color(0xFF0F172A)
val BarbarGold = Color(0xFFD97706)
val BarbarGoldSoft = Color(0xFFFEF3C7)

// Backwards-compatible aliases so all screens inherit Deep Navy & Warm Gold automatically
val BarbarSkyBlue = BarbarNavy
val BarbarSkyBlueSoft = BarbarGoldSoft
val BarbarPink = BarbarNavy
val BarbarPinkSoft = BarbarGoldSoft

val BarbarBlack = Color(0xFF0F172A)
val BarbarSurface = Color(0xFFFFFFFF)
val BarbarSurfaceAlt = Color(0xFFF8FAFC)
val BarbarBorder = Color(0xFFE2E8F0)
val BarbarTextMuted = Color(0xFF64748B)
val BarbarDanger = Color(0xFFDC2626)
val BarbarSuccess = Color(0xFF16A34A)

private val BarbarLightColors = lightColorScheme(
    primary = BarbarNavy,
    onPrimary = Color.White,
    secondary = BarbarGold,
    onSecondary = Color.White,
    background = BarbarSurface,
    onBackground = BarbarBlack,
    surface = BarbarSurface,
    onSurface = BarbarBlack,
    surfaceVariant = BarbarSurfaceAlt,
    onSurfaceVariant = BarbarTextMuted,
    outline = BarbarBorder,
    error = BarbarDanger,
    onError = Color.White
)

@Composable
fun BarbarTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = BarbarLightColors,
        content = content
    )
}
