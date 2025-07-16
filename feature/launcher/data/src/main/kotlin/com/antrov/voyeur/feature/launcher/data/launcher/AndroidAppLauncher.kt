package com.antrov.voyeur.feature.launcher.data.launcher

import android.content.Context
import android.content.Intent
import com.antrov.voyeur.feature.launcher.domain.launcher.AppLauncher

class AndroidAppLauncher(private val context: Context) : AppLauncher {
    override fun launchApp(packageName: String): Boolean = runCatching {
        context.packageManager.getLaunchIntentForPackage(packageName)?.let {
            it.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(it)
            true
        } ?: false
    }.getOrElse { false }
}