package com.antrov.myokymia.feature.launcher.domain

import android.app.role.RoleManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import android.provider.Settings
import android.widget.Toast
import androidx.activity.result.ActivityResultLauncher
import androidx.annotation.RequiresApi
import timber.log.Timber

class LauncherManager(
    private val roleManagerProvider: RoleManagerProvider = RoleManagerProvider(),
    private val notifier: LauncherNotifier = LauncherNotifier(),
    navigator: LauncherNavigator? = null,
) {

    private val navigator = navigator ?: LauncherNavigator()

    fun launchChangeDefaultLauncher(
        activityContext: Context,
        launcher: ActivityResultLauncher<Intent>? = null
    ) {
        Timber.d("launchChangeDefaultLauncher called. SDK: ${Build.VERSION.SDK_INT}")
        notifier.info(activityContext, "Próba zmiany launchera...")

        if (supportsRoleFlow() && handleRoleFlow(activityContext, launcher)) {
            return
        }

        notifier.info(activityContext, "Otwieranie ustawień systemowych...")
        if (navigator.openHomeSettings(activityContext)) {
            return
        }

        if (navigator.openHomeChooser(activityContext)) {
            notifier.info(activityContext, "Otwarto wybór launchera")
        } else {
            notifier.error(activityContext, "Nie udało się otworzyć ustawień")
        }
    }

    private fun supportsRoleFlow() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q

    @RequiresApi(Build.VERSION_CODES.Q)
    private fun handleRoleFlow(
        context: Context,
        launcher: ActivityResultLauncher<Intent>? = null
    ): Boolean {
        val roleManager = roleManagerProvider.provide(context) ?: return false
        val isAvailable = roleManager.isRoleAvailable(RoleManager.ROLE_HOME)
        val isHeld = roleManager.isRoleHeld(RoleManager.ROLE_HOME)
        Timber.d("RoleManager: isAvailable=$isAvailable, isHeld=$isHeld")

        if (!isAvailable) {
            return false
        }

        if (isHeld) {
            notifier.info(context, "Aplikacja jest już domyślnym launcherem")
            return true
        }

        return try {
            val intent = roleManager.createRequestRoleIntent(RoleManager.ROLE_HOME)
            navigator.launchRoleIntent(context, launcher, intent)
            notifier.info(context, "Wysłano żądanie systemowe")
            Timber.d("Requested HOME role via RoleManager")
            true
        } catch (e: Exception) {
            Timber.d(e, "Failed to request role via RoleManager")
            notifier.error(context, "Błąd RoleManager: ${e.localizedMessage}")
            false
        }
    }

    fun launchClearDefaultLauncher(activityContext: Context) {
        Timber.d("launchClearDefaultLauncher called")
        notifier.info(activityContext, "Wybierz inny launcher, aby zrezygnować")

        if (navigator.openHomeSettings(activityContext)) {
            return
        }

        if (navigator.openAppDetails(activityContext)) {
            notifier.info(
                activityContext,
                "Wyczyść ustawienia domyślne w sekcji 'Domyślne'",
                Toast.LENGTH_LONG
            )
        } else {
            notifier.error(activityContext, "Nie udało się otworzyć ustawień")
        }
    }

    fun isDefaultLauncher(context: Context): Boolean {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            roleManagerProvider.provide(context)?.isRoleHeld(RoleManager.ROLE_HOME) ?: false
        } else {
            val intent = Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
            }
            val resolveInfo = context.packageManager.resolveActivity(intent, 0)
            resolveInfo?.activityInfo?.packageName == context.packageName
        }
    }
}

class RoleManagerProvider {
    fun provide(context: Context): RoleManager? {
        return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            context.getSystemService(RoleManager::class.java)
        } else {
            null
        }
    }
}

class LauncherNavigator() {

    fun launchRoleIntent(
        context: Context,
        launcher: ActivityResultLauncher<Intent>?,
        intent: Intent
    ) {
        if (launcher != null) {
            launcher.launch(intent)
        } else {
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
            context.startActivity(intent)
        }
    }

    fun openHomeSettings(context: Context): Boolean {
        return launchIntent(context, "Home Settings") {
            Intent(Settings.ACTION_HOME_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
    }

    fun openHomeChooser(context: Context): Boolean {
        return launchIntent(context, "Home Chooser") {
            Intent(Intent.ACTION_MAIN).apply {
                addCategory(Intent.CATEGORY_HOME)
                addCategory(Intent.CATEGORY_DEFAULT)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
    }

    fun openAppDetails(context: Context): Boolean {
        return launchIntent(context, "App Details") {
            Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", context.packageName, null)
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
        }
    }

    private inline fun launchIntent(
        context: Context,
        description: String,
        intentProvider: () -> Intent
    ): Boolean {
        return runCatching {
            context.startActivity(intentProvider())
            Timber.d("Opened $description")
        }.onFailure {
            Timber.e(it, "Failed to open $description")
        }.isSuccess
    }
}

class LauncherNotifier(
    private val toastFactory: (Context, CharSequence, Int) -> Toast = { ctx, text, duration ->
        Toast.makeText(ctx, text, duration)
    }
) {

    fun info(context: Context, message: String, duration: Int = Toast.LENGTH_SHORT) {
        show(context, message, duration)
    }

    fun error(context: Context, message: String, duration: Int = Toast.LENGTH_LONG) {
        show(context, message, duration)
    }

    private fun show(context: Context, message: String, duration: Int) {
        toastFactory(context, message, duration).show()
    }
}
