package com.orientlock.system

import android.content.Context
import android.content.pm.ActivityInfo
import android.graphics.PixelFormat
import android.hardware.display.DisplayManager
import android.os.Build
import android.view.Display
import android.view.View
import android.view.WindowManager

class OverlayOrientationController(context: Context) {

    private val windowContext: Context = run {
        val display = context.getSystemService(DisplayManager::class.java)
            ?.getDisplay(Display.DEFAULT_DISPLAY)
            ?: return@run context
        val displayContext = context.createDisplayContext(display)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            displayContext.createWindowContext(
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
                null,
            )
        } else {
            displayContext
        }
    }

    private val view = View(windowContext)

    private val windowManager =
        windowContext.getSystemService(Context.WINDOW_SERVICE) as WindowManager

    private val layoutParams = WindowManager.LayoutParams(
        0,
        0,
        WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY,
        WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE
            or WindowManager.LayoutParams.FLAG_NOT_TOUCHABLE
            or WindowManager.LayoutParams.FLAG_NOT_TOUCH_MODAL
            or WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
        PixelFormat.TRANSLUCENT,
    ).apply {
        screenOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
    }

    private var attached = false

    val currentOrientation: Int get() = layoutParams.screenOrientation

    val isHolding: Boolean
        get() = attached && layoutParams.screenOrientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED

    fun setOrientation(orientation: Int): Boolean {
        if (orientation == layoutParams.screenOrientation && attached == (orientation != ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED)) {
            return true
        }
        layoutParams.screenOrientation = orientation
        return runCatching {
            if (orientation == ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED) {
                if (attached) {
                    windowManager.removeViewImmediate(view)
                    attached = false
                }
            } else {
                if (attached) {
                    windowManager.updateViewLayout(view, layoutParams)
                } else {
                    windowManager.addView(view, layoutParams)
                    attached = true
                }
            }
            true
        }.getOrElse { false }
    }

    fun stop() {
        layoutParams.screenOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        if (attached) {
            runCatching { windowManager.removeViewImmediate(view) }
            attached = false
        }
    }
}
