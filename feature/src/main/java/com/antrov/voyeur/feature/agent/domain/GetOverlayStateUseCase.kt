package com.antrov.voyeur.feature.agent.domain

import com.antrov.voyeur.feature.agent.data.OverlayRepository
import kotlinx.coroutines.flow.StateFlow

class GetOverlayStateUseCase(private val repository: OverlayRepository) {
    operator fun invoke(): StateFlow<OverlayState?> {
        return repository.overlayStateFlow
    }
}
