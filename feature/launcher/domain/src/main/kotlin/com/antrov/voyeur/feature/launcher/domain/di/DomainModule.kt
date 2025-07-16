package com.antrov.voyeur.feature.launcher.domain.di

import com.antrov.voyeur.feature.launcher.domain.usecase.GetInstalledAppsUseCase
import com.antrov.voyeur.feature.launcher.domain.usecase.LaunchAppUseCase
import org.koin.core.module.dsl.factoryOf
import org.koin.dsl.module

val domainModule = module {
    factoryOf(::GetInstalledAppsUseCase)
    factoryOf(::LaunchAppUseCase)
}