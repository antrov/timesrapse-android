package com.antrov.voyeur.feature.agent.ui.screens.overlay

import androidx.activity.ComponentActivity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.pointerInteropFilter
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.antrov.voyeur.feature.agent.domain.OverlayState
import org.koin.androidx.compose.koinViewModel
import timber.log.Timber

@Composable
fun OverlayScreen(
    modifier: Modifier = Modifier,
    viewModel: OverlayScreenViewModel = koinViewModel(),
) {
    val overlayState = viewModel.overlayState.collectAsState()

    Box(
        modifier = modifier
            .size(82.dp)
            .clip(CircleShape)
            .background(Color.Cyan),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = when (overlayState.value) {
                OverlayState.PLACING -> "Placing"
                OverlayState.CAPTURE -> "Capture"
                OverlayState.SETUP -> "Setup"
                else -> "Unknown"
            }
        )
    }
}
