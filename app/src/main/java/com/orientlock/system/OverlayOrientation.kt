package com.orientlock.system

import android.content.pm.ActivityInfo
import com.orientlock.domain.NaturalOrientation
import com.orientlock.domain.OrientationMode

private val FIXED_MODES = listOf(
    OrientationMode.PORTRAIT,
    OrientationMode.PORTRAIT_REVERSE,
    OrientationMode.LANDSCAPE,
    OrientationMode.LANDSCAPE_REVERSE,
)

fun OrientationMode.overlayOrientationFor(
    natural: NaturalOrientation,
    pinnedRotation: Int,
): Int = when (this) {
    OrientationMode.PORTRAIT -> ActivityInfo.SCREEN_ORIENTATION_PORTRAIT
    OrientationMode.PORTRAIT_REVERSE -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT
    OrientationMode.LANDSCAPE -> ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE
    OrientationMode.LANDSCAPE_REVERSE -> ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE

    OrientationMode.CURRENT -> FIXED_MODES
        .firstOrNull { it.userRotationFor(natural) == pinnedRotation }
        ?.overlayOrientationFor(natural, pinnedRotation)
        ?: ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

    OrientationMode.AUTO -> ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
}
