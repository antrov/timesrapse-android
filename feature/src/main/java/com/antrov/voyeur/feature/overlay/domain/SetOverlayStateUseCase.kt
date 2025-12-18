package com.antrov.myokymia.feature.overlay.domain

import com.antrov.myokymia.feature.overlay.data.OverlayRepository

class SetOverlayStateUseCase(private val repository: OverlayRepository) {
    operator fun invoke(state: OverlayState) {
        repository.saveOverlayState(state)
    }
}
