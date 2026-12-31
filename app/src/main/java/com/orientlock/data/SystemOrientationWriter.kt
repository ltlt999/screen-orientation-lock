package com.orientlock.data

import com.orientlock.domain.DisplayRotation
import com.orientlock.domain.NaturalOrientation
import com.orientlock.domain.OrientationMode
import com.orientlock.domain.RotationState
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

class SystemOrientationWriter(
    private val access: SystemOrientationAccess,
    private val settle: suspend (Long) -> Unit = { delay(it) },
) {

    @Volatile
    private var cachedNatural: NaturalOrientation? = null

    private val probeMutex = Mutex()

    fun canWrite(): Boolean = access.canWrite()

    data class NaturalOrientationReading(
        val orientation: NaturalOrientation,
        val stable: Boolean,
    )

    suspend fun naturalOrientation(): NaturalOrientationReading = probeMutex.withLock {
        cachedNatural?.let { return@withLock NaturalOrientationReading(it, true) }
        val first = access.sampleNaturalOrientation()
        settle(SAMPLE_SETTLE_MS)
        val second = access.sampleNaturalOrientation()
        val stable = first == second
        if (stable) {
            cachedNatural = second
        }
        NaturalOrientationReading(second, stable)
    }

    fun readState(): RotationState =
        RotationState(userRotation = access.userRotation(), autoRotate = access.autoRotate())

    fun displayRotation(): Int = access.displayRotation()

    fun apply(
        mode: OrientationMode,
        natural: NaturalOrientation?,
        pinnedRotationForCurrent: Int,
    ) {
        when (mode) {
            OrientationMode.AUTO -> access.writeAutoRotate(true)

            OrientationMode.CURRENT -> {
                checkAngle(pinnedRotationForCurrent)
                access.writeAutoRotate(false)
                writeUserRotation(pinnedRotationForCurrent)
            }

            else -> {
                val angle = mode.userRotationFor(
                    requireNotNull(natural) { "固定角度模式需要天然朝向，AUTO 才可传 null" }
                ) ?: error("模式 $mode 不是固定角度模式")
                access.writeAutoRotate(false)
                writeUserRotation(angle)
            }
        }
    }

    private fun writeUserRotation(angle: Int) {
        checkAngle(angle)
        access.writeUserRotation(angle)
    }

    private fun checkAngle(angle: Int) {
        require(angle in DisplayRotation.NATURAL..DisplayRotation.THREE_QUARTER) {
            "非法旋转角度 $angle"
        }
    }

    private companion object {
        const val SAMPLE_SETTLE_MS = 300L
    }
}
