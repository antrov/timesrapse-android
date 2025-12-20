package com.antrov.myokymia.feature.permissions.data.repository

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.provider.Settings
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.net.toUri
import com.antrov.myokymia.feature.accessibility.core.GestureAccessibilityService
import com.antrov.myokymia.feature.permissions.domain.model.Permission
import com.antrov.myokymia.feature.permissions.domain.model.PermissionState
import com.antrov.myokymia.feature.permissions.domain.model.PermissionStatus
import com.antrov.myokymia.feature.permissions.domain.repository.PermissionsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import timber.log.Timber

class PermissionsRepositoryImpl(
    private val activity: Activity
) : PermissionsRepository {

    private val context: Context get() = activity

    private val _permissionChanges = MutableStateFlow<Map<Permission, PermissionStatus>>(emptyMap())

    override suspend fun checkPermissionStatus(permission: Permission): PermissionStatus {
        return when {
            permission.isSpecialPermission -> checkSpecialPermission(permission)
            else -> checkNormalPermission(permission)
        }
    }

    override suspend fun checkAllPermissionsStatus(): Map<Permission, PermissionStatus> {
        val statusMap = mutableMapOf<Permission, PermissionStatus>()

        Permission.getAllRequiredPermissions().forEach { permission ->
            statusMap[permission] = checkPermissionStatus(permission)
        }

        _permissionChanges.value = statusMap
        return statusMap
    }

    override suspend fun requestPermission(permission: Permission): Boolean {
        Timber.d("Requesting permission: ${permission.manifestPermission}")
        if (permission.isSpecialPermission) {
            openSpecialPermissionSettings(permission)
            return false
        }

        return try {
            val currentStatus =
                ContextCompat.checkSelfPermission(context, permission.manifestPermission)
            if (currentStatus == PackageManager.PERMISSION_GRANTED) {
                true
            } else {
                ActivityCompat.requestPermissions(
                    activity,
                    arrayOf(permission.manifestPermission),
                    getRequestCodeForPermission(permission)
                )
                false // Will be resolved in onRequestPermissionsResult
            }
        } catch (e: Exception) {
            Timber.e(e, "Error requesting permission: ${permission.manifestPermission}")
            false
        }
    }

    override suspend fun requestPermissions(permissions: List<Permission>): Map<Permission, Boolean> {
        val normalPermissions = permissions.filter { !it.isSpecialPermission }
        val specialPermissions = permissions.filter { it.isSpecialPermission }

        // Handle special permissions
        specialPermissions.forEach { permission ->
            Timber.d("Opening special permission settings for: ${permission.manifestPermission}")
            openSpecialPermissionSettings(permission)
        }

        // Handle normal permissions
        if (normalPermissions.isNotEmpty()) {
            Timber.d("Requesting normal permissions: ${normalPermissions.map { it.manifestPermission }}")
            val permissionArray = normalPermissions.map { it.manifestPermission }.toTypedArray()
            ActivityCompat.requestPermissions(
                activity, permissionArray, MULTIPLE_PERMISSIONS_REQUEST_CODE
            )
        }

        // For now, return false for all as they will be resolved in callback
        return permissions.associateWith { false }
    }

    override fun shouldShowRequestPermissionRationale(permission: Permission): Boolean {
        return ActivityCompat.shouldShowRequestPermissionRationale(
            activity, permission.manifestPermission
        )
    }

    override fun openSpecialPermissionSettings(permission: Permission) {
        when (permission) {
            Permission.SYSTEM_ALERT_WINDOW -> openOverlayPermissionSettings()
            else -> {
                Timber.w("No special settings handler for permission: ${permission.manifestPermission}")
            }
        }
    }

    override fun observePermissionChanges(): Flow<Map<Permission, PermissionStatus>> {
        return _permissionChanges.asStateFlow()
    }

    private fun checkNormalPermission(permission: Permission): PermissionStatus {
        val granted = ContextCompat.checkSelfPermission(
            context, permission.manifestPermission
        ) == PackageManager.PERMISSION_GRANTED

        val state = when {
            granted -> PermissionState.GRANTED
            shouldShowRequestPermissionRationale(permission) -> PermissionState.DENIED
            else -> PermissionState.NOT_REQUESTED
        }

        return PermissionStatus(
            permission = permission,
            state = state,
            shouldShowRationale = shouldShowRequestPermissionRationale(permission)
        )
    }

    private fun checkSpecialPermission(permission: Permission): PermissionStatus {
        val state = when (permission) {
            Permission.SYSTEM_ALERT_WINDOW -> {
                if (Settings.canDrawOverlays(context)) {
                    PermissionState.GRANTED
                } else {
                    PermissionState.SPECIAL_PERMISSION_REQUIRED
                }
            }

            Permission.ACCESSIBILITY_SERVICE -> if (GestureAccessibilityService.isServiceConnected) {
                PermissionState.GRANTED
            } else {
                PermissionState.SPECIAL_PERMISSION_REQUIRED
            }

            else -> PermissionState.NOT_REQUESTED
        }

        return PermissionStatus(
            permission = permission, state = state, shouldShowRationale = false
        )
    }

    private fun openOverlayPermissionSettings() {
        try {
            val intent = Intent(
                Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri()
            )

            activity.startActivityForResult(intent, OVERLAY_PERMISSION_REQUEST_CODE)
        } catch (e: Exception) {
            Timber.e(e, "Error opening overlay permission settings")
        }
    }

    private fun getRequestCodeForPermission(permission: Permission): Int {
        return when (permission) {
            Permission.CAMERA -> CAMERA_PERMISSION_REQUEST_CODE
            Permission.FOREGROUND_SERVICE -> FOREGROUND_SERVICE_PERMISSION_REQUEST_CODE
            Permission.POST_NOTIFICATIONS -> NOTIFICATION_PERMISSION_REQUEST_CODE
            else -> DEFAULT_PERMISSION_REQUEST_CODE
        }
    }

    companion object {
        private const val CAMERA_PERMISSION_REQUEST_CODE = 1001
        private const val FOREGROUND_SERVICE_PERMISSION_REQUEST_CODE = 1002
        private const val NOTIFICATION_PERMISSION_REQUEST_CODE = 1003
        private const val STORAGE_PERMISSION_REQUEST_CODE = 1004
        private const val OVERLAY_PERMISSION_REQUEST_CODE = 1005
        private const val MULTIPLE_PERMISSIONS_REQUEST_CODE = 1006
        private const val DEFAULT_PERMISSION_REQUEST_CODE = 1000
    }
}
