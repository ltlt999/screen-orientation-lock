package com.orientlock.system

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.orientlock.OrientLockApp
import com.orientlock.data.AndroidOrientationAccess
import com.orientlock.data.SettingsOrientationRepository
import com.orientlock.data.SystemOrientationWriter
import com.orientlock.data.settingsDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action !in HANDLED_ACTIONS) return

        val pendingResult = goAsync()
        val appContext = context.applicationContext
        CoroutineScope(SupervisorJob() + Dispatchers.Default).launch {
            try {
                val repository = SettingsOrientationRepository(
                    dataStore = appContext.settingsDataStore,
                    writer = SystemOrientationWriter(AndroidOrientationAccess(appContext)),
                )
                if (repository.snapshot().autoStartOnBoot) {
                    OrientLockApp.startOrientationServiceSafely(appContext)
                }
            } finally {
                pendingResult.finish()
            }
        }
    }

    private companion object {
        val HANDLED_ACTIONS = setOf(
            Intent.ACTION_BOOT_COMPLETED,
            "android.intent.action.QUICKBOOT_POWERON",
            Intent.ACTION_MY_PACKAGE_REPLACED,
        )
    }
}
