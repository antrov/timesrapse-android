package com.antrov.myokymia.feature.permissions.domain.model

/**
 * Represents the state of a permission
 */
enum class PermissionState {
    GRANTED,
    DENIED,
    DENIED_PERMANENTLY,
    NOT_REQUESTED,
    SPECIAL_PERMISSION_REQUIRED
}

/**
 * Data class representing the status of a specific permission
 */
data class PermissionStatus(
    val permission: Permission,
    val state: PermissionState,
    val shouldShowRationale: Boolean = false
)

/**
 * Data class representing the overall permissions status
 */
data class PermissionsState(
    val permissions: Map<Permission, PermissionStatus> = emptyMap(),
    val isLoading: Boolean = false,
    val error: String? = null
) {
    fun isPermissionGranted(permission: Permission): Boolean {
        return permissions[permission]?.state == PermissionState.GRANTED
    }

    fun areAllPermissionsGranted(): Boolean {
        return permissions.values.all { it.state == PermissionState.GRANTED }
    }

    fun getNotGrantedPermissions(): List<Permission> {
        return permissions.values
            .filter { it.state != PermissionState.GRANTED }
            .map { it.permission }
    }

    fun getNotRequestedPermissions(): List<Permission> {
        return permissions.values
            .filter { it.state == PermissionState.NOT_REQUESTED }
            .map { it.permission }
    }

    fun getSpecialPermissions(): List<Permission> {
        return permissions.values
            .filter { it.state == PermissionState.SPECIAL_PERMISSION_REQUIRED }
            .map { it.permission }
    }
}
