package com.antrov.myokymia.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.lifecycle.lifecycleScope
import com.antrov.myokymia.feature.accessibility.core.GestureAccessibilityService
import com.antrov.myokymia.feature.service.core.service.ForegroundService
import com.antrov.myokymia.ui.theme.MyokymiaTheme
import com.antrov.myokymia.feature.permissions.ui.manager.PermissionsManager
import com.antrov.myokymia.feature.launcher.domain.LauncherManager
import com.antrov.myokymia.ui.screens.home.HomeScreen
import org.koin.android.ext.android.get
import org.koin.android.ext.android.inject
import org.koin.core.parameter.parametersOf
import timber.log.Timber
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    private val permissionsManager: PermissionsManager by lazy {
        get { parametersOf(this) }
    }

    private val launcherManager: LauncherManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Check permissions and start service
        lifecycleScope.launch {
            checkPermissionsAndStartService()
        }

        setContent {
            MyokymiaTheme {
                HomeScreen(
                    permissionsManager = permissionsManager,
                    launcherManager = launcherManager
                )
            }
        }
    }

    private suspend fun checkPermissionsAndStartService() {
        // Check current permissions status
        permissionsManager.checkPermissions()

        // Request all required permissions if not granted
        if (!permissionsManager.areAllPermissionsGranted()) {
            Timber.d("Not all permissions granted, requesting...")
            permissionsManager.requestAllPermissions()
        } else {
            Timber.d("All permissions granted, starting service...")
            startForegroundServiceIfNeeded()
        }
    }

    private suspend fun startForegroundServiceIfNeeded() {
        // Check if critical permissions are granted
//        if (!permissionsManager.hasCriticalPermissions()) {
//            Timber.e("Critical permissions not granted (%s), cannot start service", permissionsManager.getMissingCriticalPermissions().joinToString { it.name })
//            return
//        }

        // Start the foreground service
        if (!isServiceRunning()) {
            val intent = Intent(this, ForegroundService::class.java)
            startService(intent)
            Timber.d("Foreground service started")
        } else {
            Timber.d("Foreground service already running")
        }
    }

    private fun isServiceRunning(): Boolean {
        // You can implement service running check here if needed
        // For now, we'll assume it's not running to avoid complexity
        return false
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)

        // Delegate to permissions manager for special permissions
        permissionsManager.onActivityResult(requestCode, resultCode)

        // Check if we can start the service now
        lifecycleScope.launch {
            if (permissionsManager.areAllPermissionsGranted()) {
                startForegroundServiceIfNeeded()
            }
        }
    }

    @Composable
    fun Greeting(name: String, modifier: Modifier = Modifier) {
        Text(
            text = "Hello $name!", modifier = modifier
        )
    }

    @Preview(showBackground = true)
    @Composable
    fun GreetingPreview() {
        MyokymiaTheme {
            Greeting("Android")
        }
    }
}