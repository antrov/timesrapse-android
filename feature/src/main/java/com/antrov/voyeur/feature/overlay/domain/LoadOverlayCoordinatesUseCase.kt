package com.antrov.voyeur.feature.overlay.domain

import com.antrov.voyeur.feature.overlay.data.OverlayRepository

class LoadOverlayCoordinatesUseCase(private val repository: OverlayRepository) {
    operator fun invoke(): Pair<Int, Int>? {
        return repository.getCoordinates()
    }
}
