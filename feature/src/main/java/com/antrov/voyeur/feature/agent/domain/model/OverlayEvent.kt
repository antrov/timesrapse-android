package com.antrov.voyeur.feature.agent.domain.model

/**
 * Domain model for overlay events.
 * These events represent business logic actions that can happen with the overlay.
 */
sealed class OverlayEvent {
    /**
     * User moved the overlay to a new position
     */
    data class OverlayMoved(val x: Int, val y: Int) : OverlayEvent()

    /**
     * User tapped on the overlay
     */
    object OverlayTapped : OverlayEvent()

    /**
     * User tapped outside the overlay
     */
    object OutsideTapped : OverlayEvent()

    /**
     * System overlay permission is required
     */
    object PermissionRequired : OverlayEvent()

    /**
     * Overlay was shown
     */
    object OverlayShown : OverlayEvent()

    /**
     * Overlay was hidden
     */
    object OverlayHidden : OverlayEvent()

    /**
     * Overlay touch mode changed
     */
    data class TouchModeChanged(val isTouchable: Boolean) : OverlayEvent()
}
