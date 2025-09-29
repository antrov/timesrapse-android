package com.antrov.voyeur.feature.overlay.di

import android.content.Context
import android.content.SharedPreferences
import com.antrov.voyeur.feature.overlay.data.OverlayDataSource
import com.antrov.voyeur.feature.overlay.data.OverlayRepository
import com.antrov.voyeur.feature.overlay.data.repository.OverlayEventRepositoryImpl
import com.antrov.voyeur.feature.overlay.domain.GetOverlayStateUseCase
import com.antrov.voyeur.feature.overlay.domain.LoadOverlayCoordinatesUseCase
import com.antrov.voyeur.feature.overlay.domain.SaveOverlayCoordinatesUseCase
import com.antrov.voyeur.feature.overlay.domain.SetOverlayStateUseCase
import com.antrov.voyeur.feature.overlay.domain.repository.OverlayEventRepository
import com.antrov.voyeur.feature.overlay.domain.usecase.EmitOverlayEventUseCase
import com.antrov.voyeur.feature.overlay.domain.usecase.ObserveOverlayEventsUseCase
import com.antrov.voyeur.feature.overlay.ui.controller.ViewfinderOverlayController
import com.antrov.voyeur.feature.overlay.ui.controller.BackgroundOverlayController
import com.antrov.voyeur.feature.overlay.ui.controller.ControlsOverlayController
import com.antrov.voyeur.feature.overlay.ui.manager.OverlayManager
import org.koin.core.module.dsl.viewModelOf
import org.koin.dsl.module

val overlayModule = module {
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

    // New specialized overlay controllers
    single { ViewfinderOverlayController(get(), get()) }
    single { BackgroundOverlayController(get(), get(), get()) }
    single { ControlsOverlayController(get(), get()) }

    // Overlay manager to coordinate all overlays
    single { OverlayManager(get(), get(), get()) }
}