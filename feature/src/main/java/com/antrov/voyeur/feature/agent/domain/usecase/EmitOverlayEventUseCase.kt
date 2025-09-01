package com.antrov.voyeur.feature.agent.domain.usecase

import com.antrov.voyeur.feature.agent.domain.model.OverlayEvent
import com.antrov.voyeur.feature.agent.domain.repository.OverlayEventRepository

/**
 * Use case for emitting overlay events.
 * This encapsulates the business logic for event emission.
 */
class EmitOverlayEventUseCase(
    private val overlayEventRepository: OverlayEventRepository
) {
    /**
     * Emit an overlay event asynchronously
     */
    suspend operator fun invoke(event: OverlayEvent) {
        overlayEventRepository.emitEvent(event)
    }

    /**
     * Try to emit an overlay event immediately without suspending
     */
    fun tryEmit(event: OverlayEvent): Boolean {
        return overlayEventRepository.tryEmitEvent(event)
    }
}
