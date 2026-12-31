package com.orientlock.data

import com.orientlock.domain.DisplayRotation
import com.orientlock.domain.NaturalOrientation

class FakeOrientationAccess(
    var canWriteResult: Boolean = true,
    var rotation: Int = DisplayRotation.NATURAL,
    var writesSucceed: Boolean = true,
) : SystemOrientationAccess {

    val writes = mutableListOf<String>()

    var sampleCalls = 0

    private var autoRotateOn = true

    private val naturalSamples = ArrayDeque<NaturalOrientation>()

    override fun canWrite(): Boolean = canWriteResult

    override fun userRotation(): Int = rotation

    override fun autoRotate(): Boolean = autoRotateOn

    override fun writeAutoRotate(enabled: Boolean): Boolean {
        writes += if (enabled) "auto:on" else "auto:off"
        if (!writesSucceed) return false
        autoRotateOn = enabled
        return true
    }

    override fun writeUserRotation(angle: Int): Boolean {
        writes += "angle:$angle"
        if (!writesSucceed) return false
        rotation = angle
        return true
    }

    override fun displayRotation(): Int = rotation

    override fun sampleNaturalOrientation(): NaturalOrientation {
        sampleCalls++
        return if (naturalSamples.size > 1) naturalSamples.removeFirst()
        else naturalSamples.lastOrNull() ?: NaturalOrientation.PORTRAIT
    }

    fun reportNatural(value: NaturalOrientation) {
        naturalSamples.clear()
        naturalSamples.addLast(value)
    }

    fun reportNaturalOnce(first: NaturalOrientation, second: NaturalOrientation) {
        naturalSamples.clear()
        naturalSamples.addLast(first)
        naturalSamples.addLast(second)
    }
}
