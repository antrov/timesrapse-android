package com.antrov.myokymia.feature.permissions.domain.model

import android.Manifest

/**
 * Enum representing all permissions used by the application
 */
enum class Permission(
    val manifestPermission: String,
    val description: String,
    val isSpecialPermission: Boolean = false
) {
    CAMERA(
        manifestPermission = Manifest.permission.CAMERA,
        description = "Access to camera for capturing photos and videos"
    ),
    FOREGROUND_SERVICE(
        manifestPermission = Manifest.permission.FOREGROUND_SERVICE,
        description = "Run background services for continuous operation"
    ),
    POST_NOTIFICATIONS(
        manifestPermission = Manifest.permission.POST_NOTIFICATIONS,
        description = "Show notifications to the user"
    ),
    SYSTEM_ALERT_WINDOW(
        manifestPermission = Manifest.permission.SYSTEM_ALERT_WINDOW,
        description = "Display overlays on top of other applications",
        isSpecialPermission = true
    ),
    ACCESSIBILITY_SERVICE(
        manifestPermission = Manifest.permission.BIND_ACCESSIBILITY_SERVICE,
        description = "Enable accessibility features for enhanced user experience",
        isSpecialPermission = true
    );

    companion object {
        fun fromManifestPermission(manifestPermission: String): Permission? {
            return entries.find { it.manifestPermission == manifestPermission }
        }

        fun getAllRequiredPermissions(): List<Permission> {
            return entries
        }

        fun getNormalPermissions(): List<Permission> {
            return entries.filter { !it.isSpecialPermission }
        }

        fun getSpecialPermissions(): List<Permission> {
            return entries.filter { it.isSpecialPermission }
        }
    }
}
