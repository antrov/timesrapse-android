package com.antrov.voyeur.ui.screens.home

import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrov.voyeur.feature.agent.domain.model.OverlayEvent
import com.antrov.voyeur.feature.agent.domain.usecase.ObserveOverlayEventsUseCase
import com.antrov.voyeur.feature.agent.ui.controller.FloatingOverlayController
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import timber.log.Timber

class HomeScreenViewModel(
    private val overlayController: FloatingOverlayController,
    private val observeOverlayEventsUseCase: ObserveOverlayEventsUseCase,
): ViewModel()  {

    init {
        // Observe overlay events and react to them
        viewModelScope.launch {
            observeOverlayEventsUseCase().collectLatest { event ->
                handleOverlayEvent(event)
            }
        }
    }

    fun toggleOverlay(activity: ComponentActivity) {
        if (overlayController.isOverlayShown) {
            overlayController.removeOverlay()
        } else {
            overlayController.showOverlay(activity)
        }
    }

    private fun handleOverlayEvent(event: OverlayEvent) {
        when (event) {
            is OverlayEvent.OverlayMoved -> {
                Timber.d("Overlay moved to: x=${event.x}, y=${event.y}")
                // Handle position change if needed for UI state
            }
            is OverlayEvent.OverlayTapped -> {
                Timber.d("Overlay was tapped")
                // Handle tap event - maybe show/hide controls
            }
            is OverlayEvent.OutsideTapped -> {
                Timber.d("Outside overlay was tapped")
                // Handle outside tap - maybe hide overlay or minimize
            }
            is OverlayEvent.OverlayShown -> {
                Timber.d("Overlay was shown")
                // Update UI state to reflect overlay is visible
            }
            is OverlayEvent.OverlayHidden -> {
                Timber.d("Overlay was hidden")
                // Update UI state to reflect overlay is hidden
            }
            is OverlayEvent.TouchModeChanged -> {
                Timber.d("Touch mode changed to: ${event.isTouchable}")
                // Update UI to reflect touch mode change
            }
            is OverlayEvent.PermissionRequired -> {
                Timber.d("Overlay permission is required")
                // Handle permission request flow
            }
        }
    }
}