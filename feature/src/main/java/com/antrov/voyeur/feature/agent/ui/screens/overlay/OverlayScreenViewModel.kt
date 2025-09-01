package com.antrov.voyeur.feature.agent.ui.screens.overlay

import androidx.lifecycle.ViewModel
import com.antrov.voyeur.feature.agent.domain.GetOverlayStateUseCase

class OverlayScreenViewModel(
    getOverlayStateUseCase: GetOverlayStateUseCase,
) : ViewModel() {

    var overlayState = getOverlayStateUseCase()
}