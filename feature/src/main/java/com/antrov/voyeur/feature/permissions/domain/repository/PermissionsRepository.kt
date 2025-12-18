package com.antrov.myokymia.feature.permissions.domain.repository

import android.accessibilityservice.AccessibilityService
import com.antrov.myokymia.feature.permissions.domain.model.Permission
import com.antrov.myokymia.feature.permissions.domain.model.PermissionStatus
import kotlinx.coroutines.flow.Flow

interface PermissionsRepository {
    /**
     * Check the current status of a specific permission
     */
    suspend fun checkPermissionStatus(permission: Permission): PermissionStatus

    /**
     * Check the status of all permissions
     */
    suspend fun checkAllPermissionsStatus(): Map<Permission, PermissionStatus>

    /**
     * Request a normal permission
     */
    suspend fun requestPermission(permission: Permission): Boolean

    /**
     * Request multiple permissions at once
     */
    suspend fun requestPermissions(permissions: List<Permission>): Map<Permission, Boolean>

    /**
     * Check if we should show rationale for a permission
     */
    fun shouldShowRequestPermissionRationale(permission: Permission): Boolean

    /**
     * Open system settings for special permissions (like overlay permission)
     */
    fun openSpecialPermissionSettings(permission: Permission)

    /**
     * Flow that emits permission status changes
     */
    fun observePermissionChanges(): Flow<Map<Permission, PermissionStatus>>
}
