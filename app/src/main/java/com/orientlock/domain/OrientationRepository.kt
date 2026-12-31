package com.orientlock.domain

import kotlinx.coroutines.flow.Flow

interface OrientationRepository {

    val settings: Flow<AppSettings>

    suspend fun snapshot(): AppSettings

    suspend fun setMode(mode: OrientationMode)

    suspend fun guardTick(): Boolean

    suspend fun setAutoStartOnBoot(enabled: Boolean)

    suspend fun setPersistentNotification(enabled: Boolean)

    suspend fun setGuardEnabled(enabled: Boolean)
}
