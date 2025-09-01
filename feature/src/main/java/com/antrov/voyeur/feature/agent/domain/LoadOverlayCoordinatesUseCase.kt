package com.antrov.voyeur.feature.agent.domain

import com.antrov.voyeur.feature.agent.data.OverlayRepository

class LoadOverlayCoordinatesUseCase(private val repository: OverlayRepository) {
    operator fun invoke(): Pair<Int, Int>? {
        return repository.getCoordinates()
    }
}
