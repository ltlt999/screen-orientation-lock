package com.orientlock.data

import android.content.Context
import android.hardware.display.DisplayManager
import android.provider.Settings
import android.view.Display
import android.view.Surface
import com.orientlock.domain.NaturalOrientation
import com.orientlock.domain.naturalOrientationFrom

interface SystemOrientationAccess {
    fun canWrite(): Boolean
    fun userRotation(): Int
    fun autoRotate(): Boolean

    fun writeAutoRotate(enabled: Boolean): Boolean

    fun writeUserRotation(angle: Int): Boolean

    fun displayRotation(): Int

    fun sampleNaturalOrientation(): NaturalOrientation
}

class AndroidOrientationAccess(private val context: Context) : SystemOrientationAccess {

    private val resolver get() = context.contentResolver

    override fun canWrite(): Boolean = Settings.System.canWrite(context)

    override fun userRotation(): Int = Settings.System.getInt(
        resolver, Settings.System.USER_ROTATION, Surface.ROTATION_0
    )

    override fun autoRotate(): Boolean = Settings.System.getInt(
        resolver, Settings.System.ACCELEROMETER_ROTATION, 1
    ) != 0

    override fun writeAutoRotate(enabled: Boolean): Boolean = putIntSafely(
        Settings.System.ACCELEROMETER_ROTATION,
        if (enabled) 1 else 0,
    )

    override fun writeUserRotation(angle: Int): Boolean =
        putIntSafely(Settings.System.USER_ROTATION, angle)

    private fun putIntSafely(key: String, value: Int): Boolean = try {
        Settings.System.putInt(resolver, key, value)
    } catch (e: SecurityException) {
        false
    }

    override fun displayRotation(): Int =
        (context.getSystemService(Context.DISPLAY_SERVICE) as? DisplayManager)
            ?.getDisplay(Display.DEFAULT_DISPLAY)
            ?.rotation
            ?: Surface.ROTATION_0

    override fun sampleNaturalOrientation(): NaturalOrientation {
        val metrics = context.resources.displayMetrics
        return naturalOrientationFrom(
            widthPx = metrics.widthPixels,
            heightPx = metrics.heightPixels,
            rotation = displayRotation(),
        )
    }
}
