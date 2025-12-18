package com.antrov.myokymia.feature.permissions.domain.usecase

import android.accessibilityservice.AccessibilityService
import com.antrov.myokymia.feature.permissions.domain.model.Permission
import com.antrov.myokymia.feature.permissions.domain.model.PermissionState
import com.antrov.myokymia.feature.permissions.domain.model.PermissionStatus
import com.antrov.myokymia.feature.permissions.domain.model.PermissionsState
import com.antrov.myokymia.feature.permissions.domain.repository.PermissionsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import timber.log.Timber

class PermissionsUseCase(
    private val repository: PermissionsRepository
) {

    suspend fun checkAllPermissions(): PermissionsState {
        return try {
            val permissionsStatus = repository.checkAllPermissionsStatus()
            PermissionsState(permissions = permissionsStatus)
        } catch (e: Exception) {
            Timber.e(e, "Error checking permissions")
            PermissionsState(error = e.message)
        }
    }

    suspend fun requestRequiredPermissions(): PermissionsState {
        return try {
            val currentState = checkAllPermissions()
            val deniedPermissions = currentState.getNotGrantedPermissions()

            if (deniedPermissions.isEmpty()) {
                Timber.d("All required permissions are already granted")
                return currentState
            }

            repository.requestPermissions(deniedPermissions)

            checkAllPermissions()
        } catch (e: Exception) {
            Timber.e(e, "Error requesting permissions")
            PermissionsState(error = e.message)
        }
    }

    suspend fun requestSpecificPermission(permission: Permission): Boolean {
        return try {
            if (permission.isSpecialPermission) {
                repository.openSpecialPermissionSettings(permission)
                false // Special permissions can't be granted immediately
            } else {
                repository.requestPermission(permission)
            }
        } catch (e: Exception) {
            Timber.e(e, "Error requesting permission: ${permission.manifestPermission}")
            false
        }
    }

    fun observePermissionChanges(): Flow<PermissionsState> {
        return repository.observePermissionChanges()
            .map { permissions ->
                PermissionsState(permissions = permissions)
            }
    }

    suspend fun areAllRequiredPermissionsGranted(): Boolean {
        val state = checkAllPermissions()
        return state.areAllPermissionsGranted()
    }

}
