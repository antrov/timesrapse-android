package com.antrov.myokymia.feature.overlay.domain

import com.antrov.myokymia.feature.overlay.data.OverlayRepository

class SaveOverlayCoordinatesUseCase(private val repository: OverlayRepository) {
    operator fun invoke(coordinates: Coordinates) {
        repository.saveCoordinates(coordinates)
    }
}
