package com.antrov.myokymia.feature.overlay.domain.model

/**
 * Enumeration of overlay types for type-safe identification
 */
enum class OverlayType {
    VIEWFINDER, BACKGROUND, CONTROLS,
}

/**
 * Domain model for overlay events.
 * These events represent business logic actions that can happen with the overlay.
 */
sealed class OverlayEvent(val overlayType: OverlayType) {
    /**
     * User moved the overlay to a new position
     */
    data class OverlayMoved(
        val x: Int,
        val y: Int,
        val centerX: Int,
        val centerY: Int,
        private val type: OverlayType
    ) : OverlayEvent(type)

    /**
     * User tapped on the overlay
     */
    data class OverlayTapped(private val type: OverlayType) : OverlayEvent(type)

    /**
     * User tapped outside the overlay
     */
    data class OutsideTapped(private val type: OverlayType) : OverlayEvent(type)

    /**
     * System overlay permission is required
     */
    data class PermissionRequired(private val type: OverlayType) : OverlayEvent(type)

    /**
     * Overlay was shown
     */
    data class OverlayShown(private val type: OverlayType) : OverlayEvent(type)

    /**
     * Overlay was hidden
     */
    data class OverlayHidden(private val type: OverlayType) : OverlayEvent(type)

    /**
     * Overlay touch mode changed
     */
    data class TouchModeChanged(val isTouchable: Boolean, private val type: OverlayType) :
        OverlayEvent(type)
}
