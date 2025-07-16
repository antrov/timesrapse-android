package com.antrov.voyeur.feature.launcher.domain.usecase

import com.antrov.voyeur.feature.launcher.domain.model.ApplicationInfo
import com.antrov.voyeur.feature.launcher.domain.repository.ApplicationsRepository

class GetInstalledAppsUseCase(private val repository: ApplicationsRepository) {
    operator fun invoke(): List<ApplicationInfo> =
        repository.getInstalledApps()
}