package com.antrov.voyeur.feature.launcher.domain.launcher

fun interface AppLauncher {
    fun launchApp(packageName: String): Boolean
}