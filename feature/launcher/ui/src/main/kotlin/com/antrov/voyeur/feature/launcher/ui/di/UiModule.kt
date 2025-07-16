package com.antrov.voyeur.feature.launcher.ui.di

import com.antrov.voyeur.feature.launcher.ui.screens.main.MainViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val uiModule = module {
    viewModelOf(::MainViewModel)
}