package com.orientlock.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import com.orientlock.domain.OrientationMode

val OrientationMode.modeGradient: List<Color>
    get() = when (this) {
        OrientationMode.PORTRAIT -> listOf(PortraitStart, PortraitEnd)
        OrientationMode.PORTRAIT_REVERSE -> listOf(ReverseStart, ReverseEnd)
        OrientationMode.LANDSCAPE -> listOf(LandscapeStart, LandscapeEnd)
        OrientationMode.LANDSCAPE_REVERSE -> listOf(ReverseStart, ReverseEnd)
        OrientationMode.CURRENT -> listOf(PortraitStart, PortraitEnd)
        OrientationMode.AUTO -> listOf(AutoStart, AutoEnd)
    }

val List<Color>.midColor: Color
    get() = if (size >= 2) lerp(first(), last(), 0.5f) else first()

val List<Color>.diagonalBrush: Brush
    get() = Brush.linearGradient(this)
