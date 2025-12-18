package com.antrov.myokymia.feature.service.di


import com.antrov.myokymia.feature.overlay.di.OverlayApi
import org.koin.dsl.module

val serviceModule = module {

    includes(OverlayApi.getModule())
//    single { ForegroundService(get()) }

}
