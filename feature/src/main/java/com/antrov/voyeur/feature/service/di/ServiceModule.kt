package com.antrov.voyeur.feature.service.di


import com.antrov.voyeur.feature.overlay.di.OverlayApi
import org.koin.dsl.module

val serviceModule = module {

    includes(OverlayApi.getModule())
//    single { ForegroundService(get()) }

}
