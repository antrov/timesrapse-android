package com.antrov.voyeur.feature.overlay.ui.manager

import android.content.Context
import androidx.activity.ComponentActivity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.antrov.voyeur.feature.overlay.domain.model.OverlayType
import com.antrov.voyeur.feature.overlay.ui.controller.BackgroundOverlayController
import com.antrov.voyeur.feature.overlay.ui.controller.BaseOverlayController
import com.antrov.voyeur.feature.overlay.ui.controller.ControlsOverlayController
import com.antrov.voyeur.feature.overlay.ui.controller.ViewfinderOverlayController
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import timber.log.Timber

/**
 * Coordinating manager for all overlay instances
 * Manages the state and lifecycle of ViewfinderOverlay, BackgroundOverlay, and ControlsOverlay
 */
class OverlayManager(
    private val viewfinderController: ViewfinderOverlayController,
    private val backgroundController: BackgroundOverlayController,
    private val controlsController: ControlsOverlayController,
) : ViewModel() {

    private val _activeOverlays = MutableStateFlow<Set<OverlayType>>(emptySet())
    val activeOverlays: StateFlow<Set<OverlayType>> = _activeOverlays.asStateFlow()

    fun showOverlay(
        overlayType: OverlayType,
        context: Context,
        centerCoordinates: Pair<Int, Int> = getDefaultPosition(overlayType)
    ) {
        Timber.d("Request to show $overlayType overlay at $centerCoordinates")
        viewModelScope.launch {
            val controller = getController(overlayType)

            controller.showOverlay(
                context = context,
                isTouchable = getTouchableBehavior(overlayType),
                centerOnCoordinates = centerCoordinates
            )

            updateActiveOverlays(overlayType, true)
            Timber.d("Showed $overlayType overlay")
        }
    }

    fun hideOverlay(overlayType: OverlayType) {
        viewModelScope.launch {
            val controller = getController(overlayType)
            controller.removeOverlay()
            updateActiveOverlays(overlayType, false)
            Timber.d("Hidden $overlayType overlay")
        }
    }

    fun toggleOverlay(overlayType: OverlayType, activity: ComponentActivity) {
        val controller = getController(overlayType)
        if (controller.isOverlayShown) {
            hideOverlay(overlayType)
        } else {
            showOverlay(overlayType, activity)
        }
    }

    fun showAllOverlays(activity: ComponentActivity) {
//        showOverlay(OverlayType.VIEWFINDER, activity, Pair(100, 200))
        showOverlay(OverlayType.BACKGROUND, activity, Pair(50, 50))
//        showOverlay(OverlayType.CONTROLS, activity, Pair(100, 400))
    }

    fun hideAllOverlays() {
        OverlayType.entries.forEach { overlayType ->
            if (getController(overlayType).isOverlayShown) {
                hideOverlay(overlayType)
            }
        }
    }

    fun setTouchable(overlayType: OverlayType, isTouchable: Boolean) {
        viewModelScope.launch {
            val controller = getController(overlayType)
            if (controller.isOverlayShown) {
                controller.setTouchable(isTouchable)
                Timber.d("Updated touchable for $overlayType to $isTouchable")
            } else {
                Timber.d("Cannot update touchable for $overlayType as it is not shown")
            }
        }
    }

    fun startRecording(context: Context) {
        viewModelScope.launch {
            // Show background recording indicator

            // Show controls if not already visible
            if (!viewfinderController.isOverlayShown) {
                showOverlay(OverlayType.VIEWFINDER, context)
            }


            if (!backgroundController.isOverlayShown) {
                showOverlay(OverlayType.BACKGROUND, context)
            }

            Timber.d("Recording started - overlays configured")
        }
    }

    fun canDrawOverlays(): Boolean {
        return viewfinderController.canDrawOverlays()
    }

    fun openOverlayPermissionSettings() {
        viewfinderController.openOverlayPermissionSettings()
    }

    private fun getController(overlayType: OverlayType): BaseOverlayController {
        return when (overlayType) {
            OverlayType.VIEWFINDER -> viewfinderController
            OverlayType.BACKGROUND -> backgroundController
            OverlayType.CONTROLS -> controlsController
        }
    }

    private fun getTouchableBehavior(overlayType: OverlayType): Boolean {
        return false
        return when (overlayType) {
            OverlayType.VIEWFINDER -> true
            OverlayType.BACKGROUND -> false
            OverlayType.CONTROLS -> true
        }
    }

    private fun getDefaultPosition(overlayType: OverlayType): Pair<Int, Int> {
        return when (overlayType) {
            OverlayType.VIEWFINDER -> Pair(250, 300)
            OverlayType.BACKGROUND -> Pair(0, 0)
            OverlayType.CONTROLS -> Pair(100, 400)
        }
    }

    private fun updateActiveOverlays(overlayType: OverlayType, isActive: Boolean) {
        val currentSet = _activeOverlays.value.toMutableSet()
        if (isActive) {
            currentSet.add(overlayType)
        } else {
            currentSet.remove(overlayType)
        }
        _activeOverlays.value = currentSet
    }

    override fun onCleared() {
        super.onCleared()
        hideAllOverlays()
    }
}
