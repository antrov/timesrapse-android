package com.antrov.voyeur.feature.overlay.domain

import com.antrov.voyeur.feature.overlay.data.OverlayRepository

class SaveOverlayCoordinatesUseCase(private val repository: OverlayRepository) {
    operator fun invoke(x: Int, y: Int) {
        repository.saveCoordinates(x, y)
    }
}
