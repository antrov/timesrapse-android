package com.antrov.voyeur.feature.launcher

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.antrov.voyeur.feature.launcher.di.launcherModule
import com.antrov.voyeur.feature.launcher.ui.screens.main.ApplicationsGrid
import org.koin.core.module.Module

object LauncherApi {
    fun getModule(): Module = launcherModule

    @Composable
    fun LauncherMainScreen(modifier: Modifier = Modifier) {
        ApplicationsGrid(modifier = modifier)
    }
}