package com.orientlock

import android.app.Application
import android.content.Context
import android.content.Intent
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import com.orientlock.system.NotificationHelper
import com.orientlock.system.OrientationService

class OrientLockApp : Application() {

    override fun onCreate() {
        super.onCreate()
        NotificationHelper(this).ensureChannel()
    }

    companion object {
        fun startOrientationServiceSafely(context: Context) {
            try {
                startNow(context)
            } catch (e: IllegalStateException) {
                WorkManager.getInstance(context).enqueueUniqueWork(
                    WORK_NAME,
                    ExistingWorkPolicy.REPLACE,
                    OneTimeWorkRequestBuilder<BootRetryWorker>().build(),
                )
            }
        }

        private fun startNow(context: Context) {
            context.startForegroundService(Intent(context, OrientationService::class.java))
        }

        private const val WORK_NAME = "orientation-service-start"
    }
}

class BootRetryWorker(
    context: Context,
    params: WorkerParameters,
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        return try {
            applicationContext.startForegroundService(
                Intent(applicationContext, OrientationService::class.java)
            )
            Result.success()
        } catch (e: IllegalStateException) {
            Result.retry()
        }
    }
}
