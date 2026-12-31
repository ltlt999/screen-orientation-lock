package com.orientlock.system

import android.content.Context
import android.content.Intent
import android.util.Log
import com.orientlock.OrientLockApp

interface ServiceGateway {
    fun start()
    fun stop()
    fun restartGuard()
}

class AndroidServiceGateway(private val context: Context) : ServiceGateway {

    override fun start() {
        OrientLockApp.startOrientationServiceSafely(context)
    }

    override fun stop() {
        context.stopService(Intent(context, OrientationService::class.java))
    }

    override fun restartGuard() {
        val active = OrientationService.activeInstance()
        if (active == null) {
            Log.i(TAG, "restartGuard：服务未运行，设置已落盘，下次启动生效")
            return
        }
        active.restartGuard()
    }

    private companion object {
        const val TAG = "AndroidServiceGateway"
    }
}
