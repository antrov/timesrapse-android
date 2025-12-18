package com.antrov.myokymia.feature.overlay.domain

import com.antrov.myokymia.feature.overlay.data.OverlayRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

class GetOverlayStateUseCase(private val repository: OverlayRepository) {
    operator fun invoke(): StateFlow<OverlayState> {
        return repository.overlayStateFlow
    }
}
