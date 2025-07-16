package com.antrov.voyeur.feature.launcher.ui.screens.main

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.antrov.voyeur.feature.launcher.domain.model.ApplicationInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.koin.androidx.compose.koinViewModel

@Composable
fun ApplicationsGrid(
    modifier: Modifier = Modifier,
    viewModel: MainViewModel = koinViewModel(),
) {
    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = "Voyeur")
            Spacer(modifier = Modifier.height(16.dp))
            ApplicationsGrid(applications = viewModel.applications)
        }
    }
}

@Composable
fun ApplicationsGrid(
    applications: StateFlow<List<ApplicationInfo>>,
) {
    val applications by applications.collectAsState()

    applications.forEach { application ->
        Text(
            text = application.appName,

            )
    }
}

@Preview(showBackground = true)
@Composable
fun MainScreenPreview() {
    ApplicationsGrid(
        applications = MutableStateFlow(
            listOf(
                ApplicationInfo(
                    appName = "Sample App",
                    packageName = "com.example.sample.app",
                )
            )
        )
    )
}