package com.antrov.voyeur.core.di

import com.antrov.voyeur.feature.launcher.ui.screens.main.MainViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val appModule = module {
    viewModelOf(::MainViewModel)
}