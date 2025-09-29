package com.antrov.voyeur.feature.overlay.ui.controller

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.antrov.voyeur.feature.overlay.domain.GetOverlayStateUseCase
import com.antrov.voyeur.feature.overlay.domain.SetOverlayStateUseCase
import com.antrov.voyeur.feature.overlay.domain.model.OverlayType
import com.antrov.voyeur.feature.overlay.domain.usecase.EmitOverlayEventUseCase


/**
 * Overlay controller for viewfinder - shows camera trigger area
 */
class ViewfinderOverlayController(
    context: Context,
    emitOverlayEventUseCase: EmitOverlayEventUseCase,
) : BaseOverlayController(context, emitOverlayEventUseCase) {

    @Composable
    override fun OverlayContent() {
        Box(
            modifier = Modifier
                .size(82.dp)
                .clip(CircleShape)
                .background(Color.Cyan),
            contentAlignment = Alignment.Center,
        ) {}
    }

    override fun getOverlayType(): OverlayType = OverlayType.VIEWFINDER

    override fun getSizingBehavior(): SizingBehavior = SizingBehavior.WRAP_CONTENT
}

/**
 * Overlay controller for background - shows background recording indicator
 */
class BackgroundOverlayController(
    context: Context,
    emitOverlayEventUseCase: EmitOverlayEventUseCase,
    private val getOverlayStateUseCase: GetOverlayStateUseCase,
) : BaseOverlayController(context, emitOverlayEventUseCase) {

    @Composable
    override fun OverlayContent() {
        val state = getOverlayStateUseCase().collectAsStateWithLifecycle()

        FramedRoundedHole(
            modifier = Modifier.fillMaxSize(), frame = 86.dp, radius = 16.dp
        ) {
            Text(state.value.name)

        }
    }

    @Composable
    fun FramedRoundedHole(
        modifier: Modifier = Modifier,
        frame: Dp = 20.dp,
        radius: Dp = 24.dp,
        color: Color = Color.Cyan,
        content: @Composable BoxScope.() -> Unit = {},
    ) {
        Box(
            modifier.drawWithCache {
                val f = frame.toPx()
                val r = radius.toPx()
                val path = Path().apply {
                    fillType = PathFillType.EvenOdd
                    addRect(Rect(Offset.Zero, size))
                    val inner = Rect(
                        Offset(f, f),
                        Size(size.width - 2f, size.height - 2f).copy(
                                width = size.width - 2f * f,
                                height = size.height - 2f * f
                            )
                    )
                    addRoundRect(RoundRect(inner, CornerRadius(r, r)))
                }
                onDrawBehind { drawPath(path, color) }
            }, content = content
        )
    }

    override fun getOverlayType(): OverlayType = OverlayType.BACKGROUND

    override fun getSizingBehavior(): SizingBehavior = SizingBehavior.MATCH_PARENT

}

/**
 * Overlay controller for controls - shows recording controls
 */
class ControlsOverlayController(
    context: Context,
    emitOverlayEventUseCase: EmitOverlayEventUseCase,
) : BaseOverlayController(context, emitOverlayEventUseCase) {

    @Composable
    override fun OverlayContent() {
        Row(
            modifier = Modifier
                .background(
                    Color.Black.copy(alpha = 0.8f), shape = MaterialTheme.shapes.large
                )
                .padding(12.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Record button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Red)
            )

            // Stop button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(MaterialTheme.shapes.small)
                    .background(Color.Gray)
            )

            // Settings button
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color.Blue)
            )
        }
    }

    override fun getOverlayType(): OverlayType = OverlayType.CONTROLS

    override fun getSizingBehavior(): SizingBehavior = SizingBehavior.WRAP_CONTENT
}
