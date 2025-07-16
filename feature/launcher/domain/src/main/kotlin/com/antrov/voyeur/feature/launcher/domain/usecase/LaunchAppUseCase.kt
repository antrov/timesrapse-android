package com.antrov.voyeur.feature.launcher.domain.usecase

import com.antrov.voyeur.feature.launcher.domain.launcher.AppLauncher

class LaunchAppUseCase(private val appLauncher: AppLauncher) {
    operator fun invoke(packageName: String): Boolean =
        appLauncher.launchApp(packageName)
}