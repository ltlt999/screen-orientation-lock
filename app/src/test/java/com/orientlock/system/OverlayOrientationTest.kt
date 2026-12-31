package com.orientlock.system

import android.content.pm.ActivityInfo
import com.orientlock.domain.NaturalOrientation
import com.orientlock.domain.OrientationMode
import org.junit.Assert.assertEquals
import org.junit.Test

class OverlayOrientationTest {

    private val phone = NaturalOrientation.PORTRAIT
    private val tablet = NaturalOrientation.LANDSCAPE

    @Test
    fun `竖屏映射为竖屏`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            OrientationMode.PORTRAIT.overlayOrientationFor(phone, 0),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            OrientationMode.PORTRAIT.overlayOrientationFor(tablet, 0),
        )
    }

    @Test
    fun `横屏映射为横屏`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
            OrientationMode.LANDSCAPE.overlayOrientationFor(phone, 0),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
            OrientationMode.LANDSCAPE.overlayOrientationFor(tablet, 0),
        )
    }

    @Test
    fun `反向竖屏映射为反向竖屏`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT,
            OrientationMode.PORTRAIT_REVERSE.overlayOrientationFor(phone, 0),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT,
            OrientationMode.PORTRAIT_REVERSE.overlayOrientationFor(tablet, 0),
        )
    }

    @Test
    fun `反向横屏映射为反向横屏`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
            OrientationMode.LANDSCAPE_REVERSE.overlayOrientationFor(phone, 0),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
            OrientationMode.LANDSCAPE_REVERSE.overlayOrientationFor(tablet, 0),
        )
    }

    @Test
    fun `自动模式撤下接管`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            OrientationMode.AUTO.overlayOrientationFor(phone, 0),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            OrientationMode.AUTO.overlayOrientationFor(tablet, 0),
        )
    }

    @Test
    fun `当前方向在手机上按固定角度反查出绝对方向`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            OrientationMode.CURRENT.overlayOrientationFor(phone, 0),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
            OrientationMode.CURRENT.overlayOrientationFor(phone, 1),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT,
            OrientationMode.CURRENT.overlayOrientationFor(phone, 2),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
            OrientationMode.CURRENT.overlayOrientationFor(phone, 3),
        )
    }

    @Test
    fun `当前方向在平板上映射是反过来的`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
            OrientationMode.CURRENT.overlayOrientationFor(tablet, 0),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            OrientationMode.CURRENT.overlayOrientationFor(tablet, 1),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_LANDSCAPE,
            OrientationMode.CURRENT.overlayOrientationFor(tablet, 2),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_REVERSE_PORTRAIT,
            OrientationMode.CURRENT.overlayOrientationFor(tablet, 3),
        )
    }

    @Test
    fun `当前方向的固定角度越界时撤下接管而不是锁错方向`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED,
            OrientationMode.CURRENT.overlayOrientationFor(phone, 9),
        )
    }

    @Test
    fun `四个固定模式的映射与固定角度无关`() {
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_PORTRAIT,
            OrientationMode.PORTRAIT.overlayOrientationFor(phone, 3),
        )
        assertEquals(
            ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE,
            OrientationMode.LANDSCAPE.overlayOrientationFor(tablet, 7),
        )
    }
}
