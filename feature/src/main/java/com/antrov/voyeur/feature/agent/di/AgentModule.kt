package com.antrov.voyeur.feature.agent.di

import android.content.Context
import android.content.SharedPreferences
import com.antrov.voyeur.feature.agent.data.OverlayDataSource
import com.antrov.voyeur.feature.agent.data.OverlayRepository
import com.antrov.voyeur.feature.agent.data.repository.OverlayEventRepositoryImpl
import com.antrov.voyeur.feature.agent.domain.GetOverlayStateUseCase
import com.antrov.voyeur.feature.agent.domain.LoadOverlayCoordinatesUseCase
import com.antrov.voyeur.feature.agent.domain.SaveOverlayCoordinatesUseCase
import com.antrov.voyeur.feature.agent.domain.SetOverlayStateUseCase
import com.antrov.voyeur.feature.agent.domain.repository.OverlayEventRepository
import com.antrov.voyeur.feature.agent.domain.usecase.EmitOverlayEventUseCase
import com.antrov.voyeur.feature.agent.domain.usecase.ObserveOverlayEventsUseCase
import com.antrov.voyeur.feature.agent.ui.controller.FloatingOverlayController
import com.antrov.voyeur.feature.agent.ui.screens.overlay.OverlayScreenViewModel
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val agentModule = module {
    viewModelOf(::OverlayScreenViewModel)

    single<SharedPreferences> { get<Context>().getSharedPreferences("overlay_prefs", Context.MODE_PRIVATE) }
    single { OverlayDataSource(get()) }
    single { OverlayRepository(get()) }
    single { SaveOverlayCoordinatesUseCase(get()) }
    single { LoadOverlayCoordinatesUseCase(get()) }
    single { GetOverlayStateUseCase(get()) }
    single { SetOverlayStateUseCase(get()) }

    // Event system components
    single<OverlayEventRepository> { OverlayEventRepositoryImpl() }
    single { EmitOverlayEventUseCase(get()) }
    single { ObserveOverlayEventsUseCase(get()) }

    single { FloatingOverlayController(get(), get()) }
}