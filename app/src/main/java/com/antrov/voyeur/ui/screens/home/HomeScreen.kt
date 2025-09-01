package com.antrov.voyeur.ui.screens.home

import android.app.Activity
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.antrov.voyeur.feature.agent.domain.SaveOverlayCoordinatesUseCase
import com.antrov.voyeur.feature.agent.domain.SetOverlayStateUseCase
import org.koin.android.ext.android.get
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(viewModel: HomeScreenViewModel = koinViewModel()) {
    val context = LocalContext.current
    val activity = context as ComponentActivity

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Button(
                onClick = {
                    viewModel.toggleOverlay(
                        activity = activity
                    )
                }, modifier = Modifier.padding(innerPadding)
            ) {
                Text(text = "Toggle Overlay")
            }
            Button(
                onClick = {
//                    get<SaveOverlayCoordinatesUseCase>().invoke(100, 100)
//                    get<SetOverlayStateUseCase>().invoke(
//                        com.antrov.voyeur.feature.agent.domain.OverlayState.PLACING
//                    )
//                    overlayController.removeOverlay()
                }, modifier = Modifier.padding(innerPadding)
            ) {
                Text("Reset coordiantes")
            }
            Button(
                onClick = {
//                    startForegroundService()
                }, modifier = Modifier.padding(innerPadding)
            ) {
                Text(text = "Start Foreground Service")
            }

        }
    }
}