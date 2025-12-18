package com.antrov.myokymia.feature.overlay.data

import com.antrov.myokymia.feature.overlay.domain.Coordinates
import com.antrov.myokymia.feature.overlay.domain.OverlayState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber

class OverlayRepository(private val dataSource: OverlayDataSource) {

    companion object {
        val OVERLAY_STATE_DEFAULT_VALUE = OverlayState.PLACING
    }

    private val _overlayStateFlow =
        MutableStateFlow(value = dataSource.getOverlayState() ?: OVERLAY_STATE_DEFAULT_VALUE)
    val overlayStateFlow: StateFlow<OverlayState> get() = _overlayStateFlow

    fun saveCoordinates(coordinates: Coordinates) {
        dataSource.saveViewfinderCoordinates(
            x = coordinates.x,
            y = coordinates.y,
            centerX = coordinates.centerX,
            centerY = coordinates.centerY
        )
    }

    fun getCoordinates(): Coordinates? {
        val coordinates = dataSource.getViewfinderCoordinates() ?: return null
        val centerCoordinates = dataSource.getViewfinderCenterCoordinates() ?: return null
        return Coordinates(
            x = coordinates.first,
            y = coordinates.second,
            centerX = centerCoordinates.first,
            centerY = centerCoordinates.second
        )
    }

    fun saveOverlayState(state: OverlayState) {
        Timber.d("Saving overlay state: $state")
        dataSource.saveOverlayState(state)
        _overlayStateFlow.tryEmit(state)
    }
}
