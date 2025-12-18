package com.antrov.myokymia.feature.overlay.domain.usecase

import com.antrov.myokymia.feature.overlay.domain.model.OverlayEvent
import com.antrov.myokymia.feature.overlay.domain.repository.OverlayEventRepository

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
