package com.orientlock.system

import android.app.Notification
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.database.ContentObserver
import android.net.Uri
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.provider.Settings
import android.util.Log
import com.orientlock.data.AndroidOrientationAccess
import com.orientlock.data.SettingsOrientationRepository
import com.orientlock.data.SystemOrientationWriter
import com.orientlock.data.settingsDataStore
import com.orientlock.domain.AppSettings
import com.orientlock.domain.NaturalOrientation
import com.orientlock.domain.OrientationMode
import com.orientlock.domain.OrientationRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.launch
import java.lang.ref.WeakReference
import java.util.concurrent.atomic.AtomicBoolean

class OrientationService : Service() {

    companion object {
        private const val GUARD_INTERVAL_MS = 10_000L
        private const val TAG = "OrientationService"

        @Volatile
        private var lastKnownMode: OrientationMode = OrientationMode.AUTO

        @Volatile
        private var instanceRef: WeakReference<OrientationService>? = null

        fun activeInstance(): OrientationService? = instanceRef?.get()
    }

    private val job = SupervisorJob()
    private val scope = CoroutineScope(Dispatchers.Main.immediate + job)

    private lateinit var writer: SystemOrientationWriter
    private lateinit var repository: OrientationRepository
    private lateinit var notifications: NotificationHelper

    private lateinit var overlay: OverlayOrientationController

    private var lastRenderedNotification: Triple<OrientationMode, Boolean, Boolean>? = null

    private val handler = Handler(Looper.getMainLooper())

    private val guardRequested = AtomicBoolean(false)

    private var observerRegistered = false

    private val observer = object : ContentObserver(handler) {
        override fun onChange(selfChange: Boolean, uri: Uri?, flags: Int) {
            scope.launch { safeGuard() }
        }
    }

    private val heartbeat = object : Runnable {
        override fun run() {
            scope.launch { safeGuard() }
            if (guardRequested.get()) handler.postDelayed(this, GUARD_INTERVAL_MS)
        }
    }

    override fun onCreate() {
        super.onCreate()
        instanceRef = WeakReference(this)
        val access = AndroidOrientationAccess(applicationContext)
        writer = SystemOrientationWriter(access)
        repository = SettingsOrientationRepository(
            dataStore = applicationContext.settingsDataStore,
            writer = writer,
        )
        notifications = NotificationHelper(this)
        notifications.ensureChannel()

        overlay = OverlayOrientationController(this)

        scope.launch {
            repository.settings.collect { snap ->
                applyOverlay(snap)
                refreshNotification()
            }
        }
    }

    private fun applyOverlay(snap: AppSettings) {
        val natural = snap.naturalOrientation
        if (natural == null && snap.mode == OrientationMode.CURRENT) {
            return
        }
        val orientation = snap.mode.overlayOrientationFor(
            natural = natural ?: NaturalOrientation.PORTRAIT,
            pinnedRotation = snap.pinnedRotation,
        )
        if (!overlay.setOrientation(orientation)) {
            Log.w(TAG, "悬浮窗接管失败：多半是没授予「显示在其他应用上层」权限")
        }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForegroundCompat(
            notifications.build(
                currentMode = lastKnownMode,
                notificationGranted = notificationGranted(),
                lockAvailable = overlay.isHolding || writer.canWrite(),
            )
        )

        scope.launch {
            when (intent?.action) {
                NotificationHelper.ACTION_SET_PORTRAIT -> safeSelect(OrientationMode.PORTRAIT)
                NotificationHelper.ACTION_SET_LANDSCAPE -> safeSelect(OrientationMode.LANDSCAPE)
                NotificationHelper.ACTION_SET_REVERSE -> {
                    val name = intent.getStringExtra(NotificationHelper.EXTRA_REVERSE_TARGET)
                    safeSelect(OrientationMode.fromStorageName(name))
                }
                NotificationHelper.ACTION_UNLOCK -> safeSelect(OrientationMode.AUTO)
                else -> {
                    safeGuard()
                    refreshNotification()
                }
            }
        }

        startGuardIfNeeded()
        return START_STICKY
    }

    private suspend fun safeSelect(mode: OrientationMode) {
        try {
            repository.setMode(mode)
        } catch (e: Exception) {
            Log.w(TAG, "写入方向 $mode 失败", e)
        }
        refreshNotification()
    }

    private suspend fun safeGuard() {
        try {
            repository.guardTick()
        } catch (e: Exception) {
            Log.w(TAG, "守护心跳失败", e)
        }
        refreshNotification()
    }

    private fun notificationGranted(): Boolean =
        AndroidPermissionChecker.canPostNotifications(this)

    private suspend fun refreshNotification(force: Boolean = false) {
        val snap = repository.snapshot()
        lastKnownMode = snap.mode
        val granted = notificationGranted()
        val lockAvailable = overlay.isHolding || writer.canWrite()
        val key = Triple(snap.mode, granted, lockAvailable)
        if (!force && key == lastRenderedNotification) return
        lastRenderedNotification = key

        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.notify(
            NotificationHelper.NOTIFICATION_ID,
            notifications.build(
                currentMode = snap.mode,
                notificationGranted = granted,
                lockAvailable = lockAvailable,
            ),
        )
    }

    private fun startGuardIfNeeded() {
        if (!guardRequested.compareAndSet(false, true)) return
        scope.launch {
            val snap = repository.snapshot()
            if (!snap.guardEnabled) {
                guardRequested.set(false)
                return@launch
            }
            if (observerRegistered) return@launch
            observerRegistered = true
            contentResolver.registerContentObserver(
                Settings.System.getUriFor(Settings.System.USER_ROTATION), false, observer
            )
            contentResolver.registerContentObserver(
                Settings.System.getUriFor(Settings.System.ACCELEROMETER_ROTATION), false, observer
            )
            handler.post(heartbeat)
        }
    }

    private fun stopGuard() {
        guardRequested.set(false)
        handler.removeCallbacks(heartbeat)
        if (observerRegistered) {
            observerRegistered = false
            runCatching { contentResolver.unregisterContentObserver(observer) }
        }
    }

    fun restartGuard() {
        stopGuard()
        startGuardIfNeeded()
    }

    private fun startForegroundCompat(notification: Notification) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.UPSIDE_DOWN_CAKE) {
            startForeground(
                NotificationHelper.NOTIFICATION_ID,
                notification,
                ServiceInfo.FOREGROUND_SERVICE_TYPE_SPECIAL_USE,
            )
        } else {
            startForeground(NotificationHelper.NOTIFICATION_ID, notification)
        }
    }

    override fun onDestroy() {
        stopGuard()
        overlay.stop()
        scope.cancel()
        instanceRef = null
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
