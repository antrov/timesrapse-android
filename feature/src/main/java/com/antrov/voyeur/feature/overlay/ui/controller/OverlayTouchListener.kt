package com.antrov.myokymia.feature.overlay.ui.controller

import android.view.MotionEvent
import android.view.View
import kotlin.math.abs

class OverlayTouchListener(
    private val onMove: (deltaX: Float, deltaY: Float) -> Unit,
    private val onTapInside: () -> Unit,
    private val onTapOutside: () -> Unit,
) : View.OnTouchListener {
    private var downX = 0f
    private var downY = 0f
    private var lastMoveX = 0f
    private var lastMoveY = 0f

    override fun onTouch(v: View?, e: MotionEvent?): Boolean {
        when (e?.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = e.rawX
                downY = e.rawY
                lastMoveX = downX
                lastMoveY = downY
            }

            MotionEvent.ACTION_MOVE -> {
                onMove(e.rawX - lastMoveX, e.rawY - lastMoveY)
                lastMoveX = e.rawX
                lastMoveY = e.rawY
            }

            MotionEvent.ACTION_UP -> {
                val upX = e.rawX
                val upY = e.rawY
                if (abs(upX - downX) < 10 && abs(upY - downY) < 10) {
                    onTapInside()
                    v?.performClick()
                }
            }

            MotionEvent.ACTION_OUTSIDE -> {
                onTapOutside()
            }
        }
        return false
    }
}