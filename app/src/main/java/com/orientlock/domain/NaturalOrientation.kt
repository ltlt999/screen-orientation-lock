package com.orientlock.domain

enum class NaturalOrientation {
    PORTRAIT,
    LANDSCAPE,
}

object DisplayRotation {
    const val NATURAL = 0
    const val QUARTER = 1
    const val HALF = 2
    const val THREE_QUARTER = 3
}

fun naturalOrientationFrom(
    widthPx: Int,
    heightPx: Int,
    rotation: Int,
): NaturalOrientation {
    val naturalIsPortrait = when (rotation) {
        DisplayRotation.NATURAL,
        DisplayRotation.HALF -> heightPx >= widthPx

        DisplayRotation.QUARTER,
        DisplayRotation.THREE_QUARTER -> widthPx >= heightPx

        else -> heightPx >= widthPx
    }
    return if (naturalIsPortrait) NaturalOrientation.PORTRAIT else NaturalOrientation.LANDSCAPE
}
