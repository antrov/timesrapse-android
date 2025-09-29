package com.antrov.voyeur.feature.overlay.data

import com.antrov.voyeur.feature.overlay.domain.OverlayState
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import timber.log.Timber

class OverlayRepository(private val dataSource: OverlayDataSource) {

    companion object {
        val OVERLAY_STATE_DEFAULT_VALUE = OverlayState.PLACING
    }

    private val _overlayStateFlow = MutableStateFlow(value = dataSource.getOverlayState() ?: OVERLAY_STATE_DEFAULT_VALUE)
    val overlayStateFlow: StateFlow<OverlayState> get() = _overlayStateFlow

    fun saveCoordinates(x: Int, y: Int) {
        dataSource.saveCoordinates(x, y)
    }

    fun getCoordinates(): Pair<Int, Int>? {
        return dataSource.getCoordinates()
    }

    fun saveOverlayState(state: OverlayState) {
        Timber.d("Saving overlay state: $state")
        dataSource.saveOverlayState(state)
        _overlayStateFlow.tryEmit(state)
    }
}
