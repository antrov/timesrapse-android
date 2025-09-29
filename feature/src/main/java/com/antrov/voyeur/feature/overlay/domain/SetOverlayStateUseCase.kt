package com.antrov.voyeur.feature.overlay.domain

import com.antrov.voyeur.feature.overlay.data.OverlayRepository

class SetOverlayStateUseCase(private val repository: OverlayRepository) {
    operator fun invoke(state: OverlayState) {
        repository.saveOverlayState(state)
    }
}
