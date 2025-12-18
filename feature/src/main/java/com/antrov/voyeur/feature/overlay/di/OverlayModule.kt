package com.antrov.myokymia.feature.overlay.di

import android.content.Context
import android.content.SharedPreferences
import com.antrov.myokymia.feature.overlay.data.OverlayDataSource
import com.antrov.myokymia.feature.overlay.data.OverlayRepository
import com.antrov.myokymia.feature.overlay.data.repository.OverlayEventRepositoryImpl
import com.antrov.myokymia.feature.overlay.domain.GetOverlayStateUseCase
import com.antrov.myokymia.feature.overlay.domain.LoadViewfinderOverlayCoordinatesUseCase
import com.antrov.myokymia.feature.overlay.domain.SaveOverlayCoordinatesUseCase
import com.antrov.myokymia.feature.overlay.domain.SetOverlayStateUseCase
import com.antrov.myokymia.feature.overlay.domain.repository.OverlayEventRepository
import com.antrov.myokymia.feature.overlay.domain.usecase.EmitOverlayEventUseCase
import com.antrov.myokymia.feature.overlay.domain.usecase.ObserveOverlayEventsUseCase
import com.antrov.myokymia.feature.overlay.ui.controller.ViewfinderOverlayController
import com.antrov.myokymia.feature.overlay.ui.controller.BackgroundOverlayController
import com.antrov.myokymia.feature.overlay.ui.controller.ControlsOverlayController
import com.antrov.myokymia.feature.overlay.ui.manager.OverlayManager
import org.koin.dsl.module

val overlayModule = module {
    single<SharedPreferences> { get<Context>().getSharedPreferences("overlay_prefs", Context.MODE_PRIVATE) }
    single { OverlayDataSource(get()) }
    single { OverlayRepository(get()) }
    single { SaveOverlayCoordinatesUseCase(get()) }
    single { LoadViewfinderOverlayCoordinatesUseCase(get()) }
    single { GetOverlayStateUseCase(get()) }
    single { SetOverlayStateUseCase(get()) }

    // Event system components
    single<OverlayEventRepository> { OverlayEventRepositoryImpl() }
    single { EmitOverlayEventUseCase(get()) }
    single { ObserveOverlayEventsUseCase(get()) }

    // New specialized overlay controllers
    single { ViewfinderOverlayController(get(), get()) }
    single { BackgroundOverlayController(get(), get(), get(), get()) }
    single { ControlsOverlayController(get(), get()) }

    // Overlay manager to coordinate all overlays
    single { OverlayManager(get(), get(), get()) }
}