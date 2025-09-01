package com.antrov.voyeur.ui

import android.Manifest
import android.app.ActivityManager
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.antrov.voyeur.feature.agent.ui.controller.FloatingOverlayController
import com.antrov.voyeur.feature.service.core.service.ForegroundService
import com.antrov.voyeur.ui.theme.VoyeurTheme
import org.koin.android.ext.android.inject
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.core.content.PermissionChecker
import com.antrov.voyeur.feature.agent.domain.SaveOverlayCoordinatesUseCase
import com.antrov.voyeur.feature.agent.domain.SetOverlayStateUseCase
import com.antrov.voyeur.ui.screens.home.HomeScreen
import org.koin.android.ext.android.get
import org.koin.core.context.GlobalContext.get
import timber.log.Timber

class MainActivity : ComponentActivity() {

    private val FOREGROUND_SERVICE_PERMISSION_REQUEST_CODE = 1001
    private val CAMERA_PERMISSION_REQUEST_CODE = 1002

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            VoyeurTheme {
                HomeScreen()

            }
        }
    }

    fun startForegroundService() {
        if (!hasForegroundCameraPermission()) {
            requestForegroundCameraPermission()
            return
        }
        if (isMyServiceRunning(ForegroundService::class.java)) {
            Timber.d("Foreground service is already running")
            return
        }
        val intent = Intent(this, ForegroundService::class.java)
        startService(intent)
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
        VoyeurTheme {
            Greeting("Android")
        }
    }

    private fun isMyServiceRunning(serviceClass: Class<*>): Boolean {
        val manager = getSystemService(ACTIVITY_SERVICE) as ActivityManager
        for (service in manager.getRunningServices(Int.MAX_VALUE)) {
            if (serviceClass.name == service.service.className) {
                return true
            }
        }
        return false
    }

    private fun hasForegroundCameraPermission(): Boolean {
        return hasForegroundServicePermission() && hasCameraPermission() && hasNotificationPermission()
    }

    private fun requestForegroundCameraPermission() {
        if (!hasForegroundServicePermission()) {
            requestForegroundServicePermission()
        }
        if (!hasCameraPermission()) {
            requestCameraPermission()
        }
        if (!hasNotificationPermission()) {
            requestNotificationPermission()
        }
    }

    private fun hasForegroundServicePermission(): Boolean {
        return PermissionChecker.checkSelfPermission(
            this, Manifest.permission.FOREGROUND_SERVICE
        ) == PermissionChecker.PERMISSION_GRANTED
    }

    private fun requestForegroundServicePermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.FOREGROUND_SERVICE),
            FOREGROUND_SERVICE_PERMISSION_REQUEST_CODE
        )
    }

    private fun hasCameraPermission(): Boolean {
        return PermissionChecker.checkSelfPermission(
            this, Manifest.permission.CAMERA
        ) == PermissionChecker.PERMISSION_GRANTED
    }

    private fun requestCameraPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.CAMERA),
            CAMERA_PERMISSION_REQUEST_CODE
        )
    }

    private fun hasNotificationPermission(): Boolean {
        return PermissionChecker.checkSelfPermission(
            this, Manifest.permission.POST_NOTIFICATIONS
        ) == PermissionChecker.PERMISSION_GRANTED
    }

    private fun requestNotificationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(Manifest.permission.POST_NOTIFICATIONS),
            FOREGROUND_SERVICE_PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String?>,
        grantResults: IntArray,
        deviceId: Int
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults, deviceId)
        Timber.d(
            "onRequestPermissionsResult called with requestCode: $requestCode, permissions: ${permissions.joinToString()}, grantResults: ${grantResults.joinToString()}"
        )
        startForegroundService()
    }
}