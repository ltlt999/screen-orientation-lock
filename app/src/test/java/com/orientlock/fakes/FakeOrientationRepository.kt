package com.orientlock.fakes

import com.orientlock.domain.AppSettings
import com.orientlock.domain.OrientationMode
import com.orientlock.domain.OrientationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first

class FakeOrientationRepository(
    initial: AppSettings = AppSettings(),
) : OrientationRepository {

    private val state = MutableStateFlow(initial)

    val modeHistory = mutableListOf<OrientationMode>()

    var guardTickReturnValue = false

    var throwOnSetMode = false

    override val settings: Flow<AppSettings> = state

    override suspend fun snapshot(): AppSettings = state.value

    override suspend fun setMode(mode: OrientationMode) {
        if (throwOnSetMode) {
            throw SecurityException("模拟：未授予 WRITE_SETTINGS")
        }
        modeHistory += mode
        state.value = state.value.copy(mode = mode)
    }

    override suspend fun guardTick(): Boolean = guardTickReturnValue

    override suspend fun setAutoStartOnBoot(enabled: Boolean) {
        state.value = state.value.copy(autoStartOnBoot = enabled)
    }

    override suspend fun setPersistentNotification(enabled: Boolean) {
        state.value = state.value.copy(persistentNotification = enabled)
    }

    override suspend fun setGuardEnabled(enabled: Boolean) {
        state.value = state.value.copy(guardEnabled = enabled)
    }

    suspend fun awaitSettings(predicate: (AppSettings) -> Boolean): AppSettings =
        settings.first(predicate)
}
