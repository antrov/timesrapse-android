package com.antrov.voyeur.feature.launcher.di

import com.antrov.voyeur.feature.launcher.data.di.dataModule
import com.antrov.voyeur.feature.launcher.domain.di.domainModule
import com.antrov.voyeur.feature.launcher.ui.di.uiModule
import org.koin.dsl.module

val launcherModule = module {
    includes(dataModule, domainModule, uiModule)
}