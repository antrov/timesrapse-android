package com.antrov.myokymia.feature.permissions.di

import androidx.activity.ComponentActivity
import com.antrov.myokymia.feature.permissions.data.repository.PermissionsRepositoryImpl
import com.antrov.myokymia.feature.permissions.domain.repository.PermissionsRepository
import com.antrov.myokymia.feature.permissions.domain.usecase.PermissionsUseCase
import com.antrov.myokymia.feature.permissions.ui.manager.PermissionsManager
import org.koin.core.parameter.parametersOf
import org.koin.dsl.module

val permissionsModule = module {

    // Factory dla repository - będzie przyjmował Activity jako parametr
    factory<PermissionsRepository> { (activity: ComponentActivity) ->
        PermissionsRepositoryImpl(activity = activity)
    }

    // Factory dla use case
    factory { (activity: ComponentActivity) ->
        PermissionsUseCase(repository = get { parametersOf(activity) })
    }

    // Factory dla manager
    factory { (activity: ComponentActivity) ->
        PermissionsManager(permissionsUseCase = get { parametersOf(activity) })
    }
}
