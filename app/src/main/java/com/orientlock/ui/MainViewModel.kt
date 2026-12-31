package com.orientlock.ui

import android.app.Application
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.orientlock.data.SettingsOrientationRepository
import com.orientlock.data.SystemOrientationWriter
import com.orientlock.data.AndroidOrientationAccess
import com.orientlock.data.settingsDataStore
import com.orientlock.domain.AppSettings
import com.orientlock.domain.OrientationMode
import com.orientlock.domain.OrientationRepository
import com.orientlock.system.AndroidPermissionChecker
import com.orientlock.system.AndroidServiceGateway
import com.orientlock.system.PermissionChecker
import com.orientlock.system.ServiceGateway
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val settings: AppSettings = AppSettings(),
    val canWriteSettings: Boolean = false,
    val canPostNotifications: Boolean = true,
    val canDrawOverlays: Boolean = false,
    val isLoaded: Boolean = false,
) {
    val canLock: Boolean get() = canDrawOverlays || canWriteSettings
}

class MainViewModel(
    private val repository: OrientationRepository,
    private val permissions: PermissionChecker,
    private val services: ServiceGateway,
) : ViewModel() {

    private val permissionSnapshot = MutableStateFlow(
        MainUiState(
            canWriteSettings = permissions.canWriteSettings(),
            canPostNotifications = permissions.canPostNotifications(),
            canDrawOverlays = permissions.canDrawOverlays(),
        )
    )

    private val _hint = MutableStateFlow<String?>(null)
    val hint: StateFlow<String?> = _hint

    fun consumeHint() {
        _hint.value = null
    }

    val uiState: StateFlow<MainUiState> =
        combine(repository.settings, permissionSnapshot) { settings, permission ->
            MainUiState(
                settings = settings,
                canWriteSettings = permission.canWriteSettings,
                canPostNotifications = permission.canPostNotifications,
                canDrawOverlays = permission.canDrawOverlays,
                isLoaded = true,
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = MainUiState(isLoaded = false),
        )

    fun selectMode(mode: OrientationMode) {
        val canOverlay = permissions.canDrawOverlays()
        val canWrite = permissions.canWriteSettings()
        if (!canOverlay && !canWrite) {
            _hint.value = "还没有授予锁定所需的权限，请先点上方「去开启」"
            refreshPermissions()
            return
        }
        viewModelScope.launch {
            try {
                repository.setMode(mode)
            } catch (e: Exception) {
                _hint.value = "写入系统设置失败，已改用悬浮窗接管"
            }
            services.start()
        }
    }

    fun setAutoStartOnBoot(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoStartOnBoot(enabled) }
    }

    fun setPersistentNotification(enabled: Boolean) {
        viewModelScope.launch {
            repository.setPersistentNotification(enabled)
            if (!enabled) services.stop()
        }
    }

    fun setGuardEnabled(enabled: Boolean) {
        viewModelScope.launch {
            repository.setGuardEnabled(enabled)
            services.restartGuard()
        }
    }

    fun refreshPermissions() {
        permissionSnapshot.value = MainUiState(
            settings = permissionSnapshot.value.settings,
            canWriteSettings = permissions.canWriteSettings(),
            canPostNotifications = permissions.canPostNotifications(),
            canDrawOverlays = permissions.canDrawOverlays(),
        )
    }

    companion object {
        fun factory(application: Application): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                MainViewModel(
                    repository = SettingsOrientationRepository(
                        dataStore = application.settingsDataStore,
                        writer = SystemOrientationWriter(AndroidOrientationAccess(application)),
                    ),
                    permissions = AndroidPermissionChecker(application),
                    services = AndroidServiceGateway(application),
                )
            }
        }
    }
}
