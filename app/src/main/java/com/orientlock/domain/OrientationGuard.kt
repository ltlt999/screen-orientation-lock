package com.orientlock.domain

data class RotationState(val userRotation: Int, val autoRotate: Boolean)

fun shouldReapply(
    current: RotationState,
    target: OrientationMode,
    natural: NaturalOrientation,
): Boolean {
    if (target == OrientationMode.AUTO) return false
    if (target == OrientationMode.CURRENT) return current.autoRotate
    if (current.autoRotate) return true
    return current.userRotation != target.userRotationFor(natural)
}
