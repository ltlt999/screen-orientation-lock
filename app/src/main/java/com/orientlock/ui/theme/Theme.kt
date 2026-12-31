package com.orientlock.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable

private val OrientLockColorScheme = darkColorScheme(
    primary = PortraitStart,
    onPrimary = TextPrimary,
    secondary = LandscapeEnd,
    onSecondary = TextPrimary,
    background = BgTop,
    onBackground = TextPrimary,
    surface = GlassFill,
    onSurface = TextPrimary,
    surfaceVariant = GlassFill,
    onSurfaceVariant = TextSecondary,
    outline = GlassBorder,
    outlineVariant = GlassBorder,
    error = ReverseEnd,
    onError = TextPrimary,
)

@Composable
fun OrientLockTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = OrientLockColorScheme,
        typography = OrientLockTypography,
        content = content,
    )
}
