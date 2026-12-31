package com.orientlock.system

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings
import androidx.core.content.ContextCompat

interface PermissionChecker {
    fun canWriteSettings(): Boolean
    fun canPostNotifications(): Boolean

    fun canDrawOverlays(): Boolean
}

class AndroidPermissionChecker(private val context: Context) : PermissionChecker {

    override fun canWriteSettings(): Boolean = Settings.System.canWrite(context)

    override fun canPostNotifications(): Boolean =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            ContextCompat.checkSelfPermission(
                context, Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
        } else {
            true
        }

    override fun canDrawOverlays(): Boolean = Settings.canDrawOverlays(context)

    companion object {
        fun canPostNotifications(context: Context): Boolean =
            AndroidPermissionChecker(context).canPostNotifications()

        fun canDrawOverlays(context: Context): Boolean =
            AndroidPermissionChecker(context).canDrawOverlays()
    }
}
