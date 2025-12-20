package com.antrov.myokymia.ui.screens.home

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.antrov.myokymia.feature.permissions.domain.model.Permission
import com.antrov.myokymia.feature.permissions.domain.model.PermissionState
import com.antrov.myokymia.feature.permissions.domain.model.PermissionStatus
import com.antrov.myokymia.feature.permissions.ui.manager.PermissionsManager
import com.antrov.myokymia.feature.launcher.domain.LauncherManager
import timber.log.Timber


@Composable
fun HomeScreen(
    permissionsManager: PermissionsManager,
    launcherManager: LauncherManager,
) {
    val context = LocalContext.current
    val viewModel = remember {
        HomeScreenViewModel(permissionsManager)
    }

    // Launcher dla RoleManager
    val roleManagerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.StartActivityForResult()
    ) { result ->
        Timber.d("RoleManager result: ${result.resultCode}")
    }

    val permissionsState by viewModel.permissionsState.collectAsState()

    LaunchedEffect(viewModel) {
        viewModel.effect.collect { effect ->
            when (effect) {
                HomeScreenEffect.RequestDefaultLauncher -> {
                    launcherManager.launchChangeDefaultLauncher(context, roleManagerLauncher)
                }
                HomeScreenEffect.RequestClearDefaultLauncher -> {
                    launcherManager.launchClearDefaultLauncher(context)
                }
                is HomeScreenEffect.LaunchApp -> {
                    val launchIntent = context.packageManager.getLaunchIntentForPackage(effect.packageName)
                    if (launchIntent != null) {
                        context.startActivity(launchIntent)
                    } else {
                        Timber.e("Cannot launch app, no launch intent for package: ${effect.packageName}")
                    }
                }
                HomeScreenEffect.OpenAccessibilitySettings -> {
                    val accessibilityIntent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK
                    }
                    runCatching { context.startActivity(accessibilityIntent) }
                        .onFailure { error ->
                            Timber.e(error, "Failed to open accessibility settings, falling back to app details")
                            val fallbackIntent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                                data = Uri.fromParts("package", context.packageName, null)
                                flags = Intent.FLAG_ACTIVITY_NEW_TASK
                            }
                            context.startActivity(fallbackIntent)
                        }
                }
            }
        }
    }

    LifecycleResumeEffect(Unit) {
        viewModel.onResume()
        onPauseOrDispose { }
    }

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp)
        ) {
            Text(
                text = "Uprawnienia aplikacji",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(permissionsState.permissions.toList()) { (permission, status) ->
                    PermissionItem(
                        permission = permission,
                        status = status
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = { viewModel.requestAllPermissions() },
                enabled = !permissionsState.areAllPermissionsGranted()
            ) {
                Text(text = "Poproś o wszystkie uprawnienia")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.setAsDefaultLauncher() }
            ) {
                Text(text = "Ustaw jako launcher")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.clearDefaultLauncher() }
            ) {
                Text(text = "Zrezygnuj z launchera")
            }

            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = { viewModel.openAccessibilitySettings() }
            ) {
                Text(text = "Otwórz ustawienia dostępności")
            }
        }
    }
}

@Composable
private fun PermissionItem(
    permission: Permission,
    status: PermissionStatus
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = getPermissionDisplayName(permission),
            style = MaterialTheme.typography.bodyLarge
        )

        Text(
            text = if (status.state == PermissionState.GRANTED) "✅" else "❌",
            style = MaterialTheme.typography.bodyLarge
        )
    }
}

private fun getPermissionDisplayName(permission: Permission): String {
    return when (permission) {
        Permission.CAMERA -> "Kamera"
        Permission.FOREGROUND_SERVICE -> "Usługa w tle"
        Permission.POST_NOTIFICATIONS -> "Powiadomienia"
        Permission.SYSTEM_ALERT_WINDOW -> "Nakładki systemowe"
        Permission.ACCESSIBILITY_SERVICE -> "Usługa dostępności"
    }
}
