package com.antrov.voyeur.feature.permissions.ui.manager

import android.app.Activity
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrov.voyeur.feature.permissions.domain.model.Permission
import com.antrov.voyeur.feature.permissions.domain.model.PermissionsState
import com.antrov.voyeur.feature.permissions.domain.usecase.PermissionsUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Central manager for handling all permission-related operations
 * This replaces the scattered permission logic in MainActivity
 */
class PermissionsManager(
    private val permissionsUseCase: PermissionsUseCase
) : ViewModel() {

    private val _permissionsState = MutableStateFlow(PermissionsState())
    val permissionsState: StateFlow<PermissionsState> = _permissionsState.asStateFlow()

    init {
        observePermissionChanges()
    }

    /**
     * Check all permissions status
     */
    fun checkPermissions() {
        viewModelScope.launch {
            _permissionsState.value = _permissionsState.value.copy(isLoading = true)
            try {
                val state = permissionsUseCase.checkAllPermissions()
                _permissionsState.value = state
                Timber.d("Permissions checked: ${state.permissions.size} permissions")
            } catch (e: Exception) {
                _permissionsState.value = _permissionsState.value.copy(
                    isLoading = false,
                    error = e.message
                )
                Timber.e(e, "Error checking permissions")
            }
        }
    }

    /**
     * Request all required permissions
     */
    fun requestAllPermissions() {
        viewModelScope.launch {
            _permissionsState.value = _permissionsState.value.copy(isLoading = true)
            try {
                val state = permissionsUseCase.requestRequiredPermissions()
                _permissionsState.value = state
                Timber.d("Permissions requested")
            } catch (e: Exception) {
                _permissionsState.value = _permissionsState.value.copy(
                    isLoading = false,
                    error = e.message
                )
                Timber.e(e, "Error requesting permissions")
            }
        }
    }

    /**
     * Request a specific permission
     */
    fun requestPermission(permission: Permission) {
        viewModelScope.launch {
            try {
                val granted = permissionsUseCase.requestSpecificPermission(permission)
                if (granted) {
                    checkPermissions() // Refresh state
                }
                Timber.d("Permission ${permission.manifestPermission} request result: $granted")
            } catch (e: Exception) {
                Timber.e(e, "Error requesting permission: ${permission.manifestPermission}")
            }
        }
    }

    /**
     * Check if all required permissions are granted
     */
    suspend fun areAllPermissionsGranted(): Boolean {
        return permissionsUseCase.areAllRequiredPermissionsGranted()
    }

    /**
     * Check if a specific permission is granted
     */
    fun isPermissionGranted(permission: Permission): Boolean {
        return _permissionsState.value.isPermissionGranted(permission)
    }

    /**
     * Check if camera permission is granted
     */
    fun hasCameraPermission(): Boolean {
        return isPermissionGranted(Permission.CAMERA)
    }

    /**
     * Check if foreground service permission is granted
     */
    fun hasForegroundServicePermission(): Boolean {
        return isPermissionGranted(Permission.FOREGROUND_SERVICE)
    }

    /**
     * Check if notification permission is granted
     */
    fun hasNotificationPermission(): Boolean {
        return isPermissionGranted(Permission.POST_NOTIFICATIONS)
    }

    /**
     * Check if overlay permission is granted
     */
    fun hasOverlayPermission(): Boolean {
        return isPermissionGranted(Permission.SYSTEM_ALERT_WINDOW)
    }

    /**
     * Handle permission result from Activity.onRequestPermissionsResult
     */
    fun onPermissionResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        viewModelScope.launch {
            Timber.d(
                "Permission result - requestCode: $requestCode, " +
                "permissions: ${permissions.joinToString()}, " +
                "grantResults: ${grantResults.joinToString()}"
            )

            // Refresh permissions state after result
            checkPermissions()
        }
    }

    /**
     * Handle result from special permission activities (like overlay permission)
     */
    fun onActivityResult(requestCode: Int, resultCode: Int) {
        viewModelScope.launch {
            Timber.d("Activity result - requestCode: $requestCode, resultCode: $resultCode")

            // Refresh permissions state after returning from settings
            checkPermissions()
        }
    }

    private fun observePermissionChanges() {
        viewModelScope.launch {
            permissionsUseCase.observePermissionChanges()
                .collect { state ->
                    _permissionsState.value = state
                }
        }
    }

    /**
     * Clear any error state
     */
    fun clearError() {
        _permissionsState.value = _permissionsState.value.copy(error = null)
    }
}
