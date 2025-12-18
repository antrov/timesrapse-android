package com.antrov.myokymia.ui.screens.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrov.myokymia.feature.accessibility.core.GestureAccessibilityService
import com.antrov.myokymia.feature.permissions.domain.model.Permission
import com.antrov.myokymia.feature.permissions.domain.model.PermissionsState
import com.antrov.myokymia.feature.permissions.ui.manager.PermissionsManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

class HomeScreenViewModel(
    private val permissionsManager: PermissionsManager
): ViewModel() {

    private val _permissionsState = MutableStateFlow(PermissionsState())
    val permissionsState: StateFlow<PermissionsState> = _permissionsState.asStateFlow()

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
}