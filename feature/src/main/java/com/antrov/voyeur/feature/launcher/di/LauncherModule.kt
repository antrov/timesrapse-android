package com.antrov.myokymia.feature.launcher.di

import com.antrov.myokymia.feature.launcher.domain.LauncherManager
import org.koin.dsl.module

val launcherModule = module {
    single { LauncherManager() }
}

