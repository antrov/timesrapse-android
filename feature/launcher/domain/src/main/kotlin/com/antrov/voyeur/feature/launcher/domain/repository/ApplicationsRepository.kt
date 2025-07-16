package com.antrov.voyeur.feature.launcher.domain.repository

import com.antrov.voyeur.feature.launcher.domain.model.ApplicationInfo

fun interface ApplicationsRepository {
    fun getInstalledApps(): List<ApplicationInfo>
}