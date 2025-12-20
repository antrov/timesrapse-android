package com.antrov.myokymia

import android.app.Application
import com.antrov.myokymia.di.appModule
import com.antrov.myokymia.feature.launcher.di.launcherModule
import com.antrov.myokymia.feature.overlay.di.overlayModule
import com.antrov.myokymia.feature.permissions.di.permissionsModule
import com.antrov.myokymia.feature.service.di.serviceModule
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin
import timber.log.Timber

class MyokymiaApplication : Application() {

    override fun onCreate() {
        super.onCreate()

        // Initialize Timber for logging
//        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
//        }

        // Initialize Koin
        startKoin {
            androidContext(this@MyokymiaApplication)
            modules(
                permissionsModule,
                overlayModule,
                serviceModule,
                launcherModule,
                appModule,
            )
        }

        Timber.d("MyokymiaApplication initialized")
    }
}