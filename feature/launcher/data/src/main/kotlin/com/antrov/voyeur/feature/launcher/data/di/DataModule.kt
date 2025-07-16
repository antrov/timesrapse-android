package com.antrov.voyeur.feature.launcher.data.di

import com.antrov.voyeur.feature.launcher.data.launcher.AndroidAppLauncher
import com.antrov.voyeur.feature.launcher.domain.repository.ApplicationsRepository
import com.antrov.voyeur.feature.launcher.data.repository.ApplicationsRepositoryImpl
import com.antrov.voyeur.feature.launcher.domain.launcher.AppLauncher
import org.koin.core.module.dsl.bind
import org.koin.core.module.dsl.singleOf
import org.koin.dsl.module

val dataModule = module {
    singleOf(::ApplicationsRepositoryImpl) { bind<ApplicationsRepository>() }
    singleOf(::AndroidAppLauncher) { bind<AppLauncher>() }
}
