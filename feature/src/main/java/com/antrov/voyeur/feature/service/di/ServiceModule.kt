package com.antrov.voyeur.feature.service.di


import com.antrov.voyeur.feature.agent.di.AgentApi
import com.antrov.voyeur.feature.service.core.service.ForegroundService
import org.koin.dsl.module

val serviceModule = module {
    single { ForegroundService() }

    includes(AgentApi.getModule())
}
