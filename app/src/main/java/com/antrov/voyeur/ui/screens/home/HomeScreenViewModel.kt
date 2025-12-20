package com.antrov.myokymia.ui.screens.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrov.myokymia.feature.overlay.domain.GetOverlayStateUseCase
import com.antrov.myokymia.feature.overlay.domain.OverlayState
import com.antrov.myokymia.feature.permissions.domain.model.Permission
import com.antrov.myokymia.feature.permissions.domain.model.PermissionsState
import com.antrov.myokymia.feature.permissions.ui.manager.PermissionsManager
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import org.koin.core.component.KoinComponent
import timber.log.Timber

sealed interface HomeScreenEffect {
    data object RequestDefaultLauncher : HomeScreenEffect
    data object RequestClearDefaultLauncher : HomeScreenEffect
    data class LaunchApp(val packageName: String) : HomeScreenEffect
    data object OpenAccessibilitySettings : HomeScreenEffect
}

class HomeScreenViewModel(
    private val permissionsManager: PermissionsManager,
) : ViewModel(), KoinComponent {

    private val _permissionsState = MutableStateFlow(PermissionsState())
    val permissionsState: StateFlow<PermissionsState> = _permissionsState.asStateFlow()

    private val _effect = Channel<HomeScreenEffect>()
    val effect = _effect.receiveAsFlow()

    private val overlayStateUseCase: GetOverlayStateUseCase by lazy {
        getKoin().get()
    }

    init {
        observePermissions()
        checkInitialPermissions()
    }

    private fun observePermissions() {
        viewModelScope.launch {
            permissionsManager.permissionsState.collect { state ->
                _permissionsState.value = state
                Timber.d("Permissions state updated: ${state.permissions.size} permissions")
            }
        }
        viewModelScope.launch {
            overlayStateUseCase().collect { state ->
                if (state == OverlayState.CAPTURE) {
                    launchApp("com.google.android.GoogleCamera")
                }
            }
        }
    }

    private fun checkInitialPermissions() {
        viewModelScope.launch {
            permissionsManager.checkPermissions()
        }
    }

    /**
     * Request all required permissions
     */
    fun requestAllPermissions() {
        viewModelScope.launch {
            permissionsManager.requestAllPermissions()

        }
    }

    /**
     * Request a specific permission
     */
    fun requestPermission(permission: Permission) {
        viewModelScope.launch {
            permissionsManager.requestPermission(permission)
        }
    }

    /**
     * Check if all permissions are granted
     */
    fun areAllPermissionsGranted(): Boolean {
        return _permissionsState.value.areAllPermissionsGranted()
    }

    /**
     * Get list of permissions that need special handling (like overlay)
     */
    fun getSpecialPermissions(): List<Permission> {
        return _permissionsState.value.getSpecialPermissions()
    }

    /**
     * Clear any permission errors
     */
    fun clearPermissionError() {
        permissionsManager.clearError()
    }

    /**
     * Called when screen resumes - refreshes permission state
     */
    fun onResume() {
        viewModelScope.launch {
//            permissionsManager.checkPermissions()
            Timber.d("Resumed")
            if (overlayStateUseCase().value == OverlayState.CAPTURE) {
                Timber.d("Capture detected. Resuming")
                launchApp("com.google.android.GoogleCamera")
            }
        }
    }

    /**
     * Set this app as the default launcher
     */
    fun setAsDefaultLauncher() {
        viewModelScope.launch {
            _effect.send(HomeScreenEffect.RequestDefaultLauncher)
        }
    }

    /**
     * Clear this app as the default launcher (open settings)
     */
    fun clearDefaultLauncher() {
        viewModelScope.launch {
            _effect.send(HomeScreenEffect.RequestClearDefaultLauncher)
        }
    }

    fun openAccessibilitySettings() {
        viewModelScope.launch {
            _effect.send(HomeScreenEffect.OpenAccessibilitySettings)
        }
    }

    fun launchApp(packageName: String) {
        viewModelScope.launch {
            _effect.send(HomeScreenEffect.LaunchApp(packageName))
        }
    }
}
