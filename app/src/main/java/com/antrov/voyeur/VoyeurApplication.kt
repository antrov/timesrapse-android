package com.antrov.voyeur

import android.app.Application
import com.antrov.voyeur.di.appModule
import com.antrov.voyeur.feature.overlay.di.overlayModule
import com.antrov.voyeur.feature.permissions.di.permissionsModule
import com.antrov.voyeur.feature.service.di.serviceModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class VoyeurApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
//        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
//        }

        // Initialize Koin
        startKoin {
            androidContext(this@VoyeurApplication)
            modules(
                permissionsModule,
                overlayModule,
                serviceModule,
                appModule,
            )
        }

        Timber.d("VoyeurApplication initialized")
    }
}