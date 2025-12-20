package com.antrov.myokymia.ui.manager

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import timber.log.Timber

class LauncherManager {

    fun launchChangeDefaultLauncher(
        activityContext: Context,
        launcher: ActivityResultLauncher<Intent>? = null
    ) {
        Timber.d("launchChangeDefaultLauncher called. SDK: ${Build.VERSION.SDK_INT}")
        Toast.makeText(activityContext, "Próba zmiany launchera...", Toast.LENGTH_SHORT).show()

        // Android 10+ (API 29+) - use RoleManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val roleManager = activityContext.getSystemService(RoleManager::class.java)
            if (roleManager != null) {
                val isAvailable = roleManager.isRoleAvailable(RoleManager.ROLE_HOME)
                val isHeld = roleManager.isRoleHeld(RoleManager.ROLE_HOME)
                Timber.d("RoleManager: isAvailable=$isAvailable, isHeld=$isHeld")

                if (isAvailable && !isHeld) {
                    try {
                        val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
                        if (launcher != null) {
                            launcher.launch(intent)
                        } else {
                            activityContext.startActivity(intent)
                        }
                        Timber.d("Requested HOME role via RoleManager")
                        Toast.makeText(activityContext, "Wysłano żądanie systemowe", Toast.LENGTH_SHORT).show()
                        return
                    } catch (e: Exception) {
                        Timber.e(e, "Failed to request role via RoleManager")
                        Toast.makeText(activityContext, "Błąd RoleManager: ${e.localizedMessage}", Toast.LENGTH_SHORT).show()
                    }
                } else if (isHeld) {
                    Toast.makeText(activityContext, "Aplikacja jest już domyślnym launcherem", Toast.LENGTH_SHORT).show()
                    return
                }
            }
        }

        Timber.d("Proceeding to fallback methods")
        Toast.makeText(activityContext, "Otwieranie ustawień systemowych...", Toast.LENGTH_SHORT).show()

        // Fallback: Open Home Settings
        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            activityContext.startActivity(intent)
            Timber.d("Opened Home Settings")
            return
        } catch (e: Exception) {
            Timber.e(e, "Failed to open Home Settings, trying fallback")
        }

        // Last resort: Try to launch Home intent
        try {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            activityContext.startActivity(intent)
            Timber.d("Opened Home Chooser (fallback)")
            Toast.makeText(activityContext, "Otwarto wybór launchera", Toast.LENGTH_SHORT).show()
        } catch (e2: Exception) {
            Timber.e(e2, "Failed to open Home Chooser")
            Toast.makeText(activityContext, "Nie udało się otworzyć ustawień: ${e2.localizedMessage}", Toast.LENGTH_LONG).show()
        }
    }

    fun launchClearDefaultLauncher(activityContext: Context) {
        Timber.d("launchClearDefaultLauncher called")
        Toast.makeText(activityContext, "Wybierz inny launcher, aby zrezygnować", Toast.LENGTH_SHORT).show()

        try {
            val intent = Intent(Settings.ACTION_HOME_SETTINGS)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            activityContext.startActivity(intent)
            Timber.d("Opened Home Settings")
        } catch (e: Exception) {
            Timber.e(e, "Failed to open Home Settings")
            try {
                val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                    data = android.net.Uri.fromParts("package", activityContext.packageName, null)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                activityContext.startActivity(intent)
                Toast.makeText(activityContext, "Wyczyść ustawienia domyślne w sekcji 'Domyślne'", Toast.LENGTH_LONG).show()
            } catch (e2: Exception) {
                Timber.e(e2, "Failed to open App Details")
                Toast.makeText(activityContext, "Nie udało się otworzyć ustawień", Toast.LENGTH_SHORT).show()
            }
        }
    }
}
