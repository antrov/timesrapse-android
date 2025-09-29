package com.antrov.voyeur

import android.app.Application
import com.antrov.voyeur.di.appModule
import com.antrov.voyeur.feature.overlay.di.OverlayApi
import com.antrov.voyeur.feature.service.di.ServiceApi
import org.koin.android.ext.koin.androidContext
import org.koin.android.logger.AndroidLogger
import org.koin.core.context.startKoin
import org.koin.core.logger.Level
import timber.log.Timber

class VoyeurApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        initLogging()
        initDependencyInjectionTool()
    }

    private fun initDependencyInjectionTool() {
        startKoin {
            logger(AndroidLogger(Level.ERROR))
            androidContext(this@VoyeurApplication)
            modules(appModule, ServiceApi.getModule(), OverlayApi.getModule())
        }
    }

    private fun initLogging() {
        Timber.plant(Timber.DebugTree())
    }
}