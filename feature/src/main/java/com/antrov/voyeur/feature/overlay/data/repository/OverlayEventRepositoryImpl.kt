package com.antrov.myokymia.feature.overlay.data.repository

import com.antrov.myokymia.feature.overlay.domain.model.OverlayEvent
import com.antrov.myokymia.feature.overlay.domain.repository.OverlayEventRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow

/**
 * Implementation of OverlayEventRepository using SharedFlow.
 * SharedFlow is chosen because:
 * - It's hot flow (doesn't restart on new collectors)
 * - Supports multiple subscribers
 * - Can emit events even when no one is collecting
 * - Better for event-driven architecture than StateFlow
 */
class OverlayEventRepositoryImpl : OverlayEventRepository {

    private val _overlayEvents = MutableSharedFlow<OverlayEvent>(
        replay = 0, // Don't replay events to new subscribers
        extraBufferCapacity = 64, // Buffer for better performance
    )

    override val overlayEvents: Flow<OverlayEvent> = _overlayEvents.asSharedFlow()

    override suspend fun emitEvent(event: OverlayEvent) {
        _overlayEvents.emit(event)
    }

    override fun tryEmitEvent(event: OverlayEvent): Boolean {
        return _overlayEvents.tryEmit(event)
    }
}
