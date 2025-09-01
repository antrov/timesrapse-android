package com.antrov.voyeur.feature.agent.domain.usecase

import com.antrov.voyeur.feature.agent.domain.model.OverlayEvent
import com.antrov.voyeur.feature.agent.domain.repository.OverlayEventRepository
import kotlinx.coroutines.flow.Flow

/**
 * Use case for observing overlay events.
 * This provides a clean interface for the presentation layer to observe events.
 */
class ObserveOverlayEventsUseCase(
    private val overlayEventRepository: OverlayEventRepository
) {
    /**
     * Get a flow of overlay events
     */
    operator fun invoke(): Flow<OverlayEvent> {
        return overlayEventRepository.overlayEvents
    }
}
