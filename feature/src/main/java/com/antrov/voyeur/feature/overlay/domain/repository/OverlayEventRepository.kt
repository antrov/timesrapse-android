package com.antrov.myokymia.feature.overlay.domain.repository

import com.antrov.myokymia.feature.overlay.domain.model.OverlayEvent
import kotlinx.coroutines.flow.Flow

/**
 * Repository interface for overlay events.
 * This follows the Dependency Inversion principle - the domain layer defines
 * the contract, and the infrastructure layer implements it.
 */
interface OverlayEventRepository {
    /**
     * Observe overlay events as a cold Flow
     */
    val overlayEvents: Flow<OverlayEvent>

    /**
     * Emit a new overlay event
     */
    suspend fun emitEvent(event: OverlayEvent)

    /**
     * Try to emit an event immediately without suspending
     * @return true if emission was successful, false otherwise
     */
    fun tryEmitEvent(event: OverlayEvent): Boolean
}
