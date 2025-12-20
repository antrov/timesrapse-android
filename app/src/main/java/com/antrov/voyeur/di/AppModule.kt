package com.antrov.myokymia.di

import com.antrov.myokymia.ui.manager.LauncherManager
import com.antrov.myokymia.ui.screens.home.HomeScreenViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    single { LauncherManager() }

    viewModelOf(::HomeScreenViewModel)
}