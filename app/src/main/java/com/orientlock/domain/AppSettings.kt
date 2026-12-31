package com.orientlock.domain

data class AppSettings(
    val mode: OrientationMode = OrientationMode.AUTO,
    val pinnedRotation: Int = 0,
    val autoStartOnBoot: Boolean = true,
    val persistentNotification: Boolean = true,
    val guardEnabled: Boolean = true,
    val naturalOrientation: NaturalOrientation? = null,
)
