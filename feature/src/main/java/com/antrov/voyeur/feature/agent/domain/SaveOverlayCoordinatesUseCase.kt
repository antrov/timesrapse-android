package com.antrov.voyeur.feature.agent.domain

import com.antrov.voyeur.feature.agent.data.OverlayRepository

class SaveOverlayCoordinatesUseCase(private val repository: OverlayRepository) {
    operator fun invoke(x: Int, y: Int) {
        repository.saveCoordinates(x, y)
    }
}
