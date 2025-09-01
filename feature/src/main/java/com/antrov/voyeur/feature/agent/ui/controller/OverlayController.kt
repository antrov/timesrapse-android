package com.antrov.voyeur.feature.agent.ui.controller


import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import android.view.WindowManager.LayoutParams
import androidx.activity.ComponentActivity
import androidx.compose.ui.platform.ComposeView
import androidx.core.net.toUri
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.antrov.voyeur.feature.agent.domain.model.OverlayEvent
import com.antrov.voyeur.feature.agent.domain.usecase.EmitOverlayEventUseCase
import com.antrov.voyeur.feature.agent.ui.screens.overlay.OverlayScreen
import timber.log.Timber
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
//        Timber.d("Overlay touch event: action=${e.actionMasked}, x=${e.rawX}, y=${e.rawY}")
        when (e?.actionMasked) {
            MotionEvent.ACTION_DOWN -> {
                downX = e.rawX
                downY = e.rawY
                lastMoveX = downX
                lastMoveY = downY
            }

            MotionEvent.ACTION_MOVE -> {
                Timber.d("Overlay moving to x=${e.rawX}, y=${e.rawY}")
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
        return true
    }
}

class FloatingOverlayController(
    private val context: Context,
    private val emitOverlayEventUseCase: EmitOverlayEventUseCase,
) {
    private var overlayLifecycleOwner: OverlayLifecycleOwner? = null

    private var windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: ComposeView? = null

    val isOverlayShown: Boolean
        get() = overlayView != null

    enum class SizingBehavior(val layoutParam: Int) {
        WRAP_CONTENT(LayoutParams.WRAP_CONTENT), MATCH_PARENT(LayoutParams.MATCH_PARENT);
    }

    var params = LayoutParams(
        LayoutParams.WRAP_CONTENT,
        LayoutParams.WRAP_CONTENT,
        LayoutParams.TYPE_APPLICATION_OVERLAY,
        LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_LAYOUT_NO_LIMITS or LayoutParams.FLAG_NOT_TOUCH_MODAL or LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH,
        PixelFormat.TRANSLUCENT
    ).apply {
        // Ignoruj safe area - rozciągnij na cały ekran
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        // Dodatkowe ustawienia dla pełnego ekranu
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            fitInsetsTypes = 0 // Ignoruj wszystkie insets
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    fun showOverlay(
        lifecycleOwner: ComponentActivity,
        sizingBehavior: SizingBehavior = SizingBehavior.WRAP_CONTENT,
        isTouchable: Boolean = true,
        centerOnCoordinates: Pair<Int, Int> = Pair(100, 100),
    ) {
        if (overlayView != null) return

        Timber.d("showOverlay called with sizingBehavior: $sizingBehavior")

        params.width = sizingBehavior.layoutParam
        params.height = sizingBehavior.layoutParam
        params.flags = getLayoutFlags(params.flags, isTouchable)

        overlayLifecycleOwner = OverlayLifecycleOwner()

        params = params.apply {
            gravity = Gravity.TOP or Gravity.START
            x = centerOnCoordinates.first
            y = centerOnCoordinates.second
        }

        val view = ComposeView(lifecycleOwner).apply {
            setViewTreeLifecycleOwner(overlayLifecycleOwner)
            setViewTreeViewModelStoreOwner(lifecycleOwner)
            setViewTreeSavedStateRegistryOwner(lifecycleOwner)

            setContent {
                OverlayScreen()
            }
        }

        view.setOnTouchListener(
            OverlayTouchListener(
                onMove = { deltaX, deltaY ->
                    params = params.apply {
                        x += deltaX.toInt()
                        y += deltaY.toInt()
                    }
                    windowManager.updateViewLayout(view, params)
                    // Emit event using the use case
                    emitOverlayEventUseCase.tryEmit(OverlayEvent.OverlayMoved(params.x, params.y))
                },
                onTapInside = {
                    Timber.d("Overlay tapped")
                    emitOverlayEventUseCase.tryEmit(OverlayEvent.OverlayTapped)
                },
                onTapOutside = {
                    Timber.d("Overlay outside tapped")
                    emitOverlayEventUseCase.tryEmit(OverlayEvent.OutsideTapped)
                }
            )
        )

        windowManager.addView(view, params)
        overlayView = view

        // Emit overlay shown event
        emitOverlayEventUseCase.tryEmit(OverlayEvent.OverlayShown)
    }

    fun removeOverlay() {
        overlayView?.let {
            windowManager.removeView(it)
            overlayView = null
            // Emit overlay hidden event
            emitOverlayEventUseCase.tryEmit(OverlayEvent.OverlayHidden)
        }
    }

    fun canDrawOverlays(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri()
        )
        Timber.d("Will call intent package:${context.packageName}")
        if (context is Activity) {
            context.startActivityForResult(intent, REQUEST_CODE)
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }

        // Emit permission required event
        emitOverlayEventUseCase.tryEmit(OverlayEvent.PermissionRequired)
    }

    fun setTouchable(isTouchable: Boolean) {
        val flags = getLayoutFlags(params.flags, isTouchable)
        if (params.flags == flags) {
            return
        }

        windowManager.updateViewLayout(overlayView, params)

        // Emit touch mode changed event
        emitOverlayEventUseCase.tryEmit(OverlayEvent.TouchModeChanged(isTouchable))
    }

    private fun getLayoutFlags(currentFlags: Int, isTouchable: Boolean): Int {
        return if (isTouchable) {
            currentFlags and LayoutParams.FLAG_NOT_TOUCHABLE.inv()
        } else {
            currentFlags or LayoutParams.FLAG_NOT_TOUCHABLE
        }
    }

    val REQUEST_CODE = 1234
}
