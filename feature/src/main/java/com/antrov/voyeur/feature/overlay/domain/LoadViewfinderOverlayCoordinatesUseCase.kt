package com.antrov.myokymia.feature.overlay.domain

import com.antrov.myokymia.feature.overlay.data.OverlayRepository

data class Coordinates(val x: Int, val y: Int, val centerX: Int, val centerY: Int) {
    fun centerPair() = Pair(centerX, centerY)
    fun topLeftPair() = Pair(x, y)
}

class LoadViewfinderOverlayCoordinatesUseCase(private val repository: OverlayRepository) {
    operator fun invoke(): Coordinates {
        return repository.getCoordinates() ?: Coordinates(
            x = DEFAULT_X,
            y = DEFAULT_Y,
            centerX = DEFAULT_X + 100,
            centerY = DEFAULT_Y + 100
        )
    }

    companion object {
        const val DEFAULT_X = 100
        const val DEFAULT_Y = 100
    }
}
