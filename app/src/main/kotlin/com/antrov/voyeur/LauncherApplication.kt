package com.antrov.voyeur

import android.app.Application
import com.antrov.voyeur.core.di.appModule
import com.antrov.voyeur.feature.launcher.LauncherApi
import org.koin.android.ext.koin.androidContext
import org.koin.android.logger.AndroidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level

class LauncherApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initDependencyInjectionTool()
        initAnalyticsTools()
    }

    private fun initDependencyInjectionTool() {
        startKoin {
            logger(AndroidLogger(Level.ERROR))
            androidContext(this@LauncherApplication)
            modules(appModule, LauncherApi.getModule())
        }
    }

    private fun initAnalyticsTools() {
    }
}