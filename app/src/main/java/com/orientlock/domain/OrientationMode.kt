package com.orientlock.domain

enum class OrientationMode(val storageName: String, val label: String) {
    PORTRAIT("portrait", "竖屏"),

    PORTRAIT_REVERSE("portrait_reverse", "反向竖屏"),

    LANDSCAPE("landscape", "横屏"),

    LANDSCAPE_REVERSE("landscape_reverse", "反向横屏"),

    CURRENT("current", "当前方向"),

    AUTO("auto", "自动"),

    ;

    fun userRotationFor(natural: NaturalOrientation): Int? = when (this) {
        AUTO -> null
        CURRENT -> null
        PORTRAIT -> if (natural == NaturalOrientation.PORTRAIT) 0 else 1
        LANDSCAPE -> if (natural == NaturalOrientation.PORTRAIT) 1 else 0
        PORTRAIT_REVERSE -> if (natural == NaturalOrientation.PORTRAIT) 2 else 3
        LANDSCAPE_REVERSE -> if (natural == NaturalOrientation.PORTRAIT) 3 else 2
    }

    fun reversed(): OrientationMode = when (this) {
        PORTRAIT -> PORTRAIT_REVERSE
        PORTRAIT_REVERSE -> PORTRAIT
        LANDSCAPE -> LANDSCAPE_REVERSE
        LANDSCAPE_REVERSE -> LANDSCAPE
        CURRENT, AUTO -> this
    }

    companion object {
        fun fromStorageName(name: String?): OrientationMode =
            entries.firstOrNull { it.storageName == name } ?: AUTO
    }
}
