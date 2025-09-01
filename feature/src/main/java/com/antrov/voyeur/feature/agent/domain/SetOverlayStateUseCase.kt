package com.antrov.voyeur.feature.agent.domain

import com.antrov.voyeur.feature.agent.data.OverlayRepository

class SetOverlayStateUseCase(private val repository: OverlayRepository) {
    operator fun invoke(state: OverlayState) {
        repository.saveOverlayState(state)
    }
}
