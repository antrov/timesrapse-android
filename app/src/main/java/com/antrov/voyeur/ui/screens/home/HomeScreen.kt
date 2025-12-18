package com.antrov.myokymia.ui.screens.home

import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.antrov.myokymia.feature.permissions.domain.model.Permission
import com.antrov.myokymia.feature.permissions.domain.model.PermissionState
import com.antrov.myokymia.feature.permissions.domain.model.PermissionStatus
import com.antrov.myokymia.feature.permissions.ui.manager.PermissionsManager

@Composable
fun HomeScreen(
    permissionsManager: PermissionsManager? = null
) {
    val viewModel = remember {
        if (permissionsManager != null) {
            HomeScreenViewModel(permissionsManager)
        } else {
            // Fallback - rzucamy wyjątek jeśli nie przekazano PermissionsManager
            throw IllegalStateException("PermissionsManager is required for HomeScreen")
        }
    }

    val permissionsState by viewModel.permissionsState.collectAsState()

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
    }
}