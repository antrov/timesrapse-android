package com.antrov.voyeur.feature.launcher.data.repository

import com.antrov.voyeur.feature.launcher.domain.model.ApplicationInfo
import com.antrov.voyeur.feature.launcher.domain.repository.ApplicationsRepository

class ApplicationsRepositoryImpl : ApplicationsRepository {
    override fun getInstalledApps(): List<ApplicationInfo> =
        listOf(
            ApplicationInfo(
                packageName = "com.antrov.voyeur.feature.launcher",
                appName = "Voyeur Launcher"
            ),
            ApplicationInfo(
                packageName = "com.antrov.voyeur.feature.settings",
                appName = "Voyeur Settings"
            ),
        )
}