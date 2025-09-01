package com.antrov.voyeur.feature.agent.data

import com.antrov.voyeur.feature.agent.domain.OverlayState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class OverlayRepository(private val dataSource: OverlayDataSource) {

    private val _overlayStateFlow = MutableStateFlow<OverlayState?>(null)
    val overlayStateFlow: StateFlow<OverlayState?> get() = _overlayStateFlow

    init {
        _overlayStateFlow.value = dataSource.getOverlayState()
    }

    fun saveCoordinates(x: Int, y: Int) {
        dataSource.saveCoordinates(x, y)
    }

    fun getCoordinates(): Pair<Int, Int>? {
        return dataSource.getCoordinates()
    }

    fun saveOverlayState(state: OverlayState) {
        dataSource.saveOverlayState(state)
        _overlayStateFlow.value = state
    }
}
