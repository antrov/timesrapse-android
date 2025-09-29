package com.antrov.voyeur.ui.screens.home

import androidx.activity.ComponentActivity
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import org.koin.androidx.compose.koinViewModel

@Composable
fun HomeScreen(viewModel: HomeScreenViewModel = koinViewModel()) {
    val activity = LocalActivity.current as ComponentActivity

    Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Button(
                onClick = {
                }, modifier = Modifier.padding(innerPadding)
            ) {
                Text(text = "Toggle Overlay")
            }
            Button(
                onClick = {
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