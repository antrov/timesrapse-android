package com.antrov.myokymia.feature.overlay.ui.controller

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.PixelFormat
import android.os.Build
import android.provider.Settings
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.view.WindowManager.LayoutParams
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.ComposeView
import androidx.core.net.toUri
import androidx.lifecycle.setViewTreeLifecycleOwner
import androidx.lifecycle.setViewTreeViewModelStoreOwner
import androidx.savedstate.setViewTreeSavedStateRegistryOwner
import com.antrov.myokymia.feature.overlay.domain.model.OverlayEvent
import com.antrov.myokymia.feature.overlay.domain.model.OverlayType
import com.antrov.myokymia.feature.overlay.domain.usecase.EmitOverlayEventUseCase
import timber.log.Timber

/**
 * Base class for all overlay controllers providing common functionality
 */
abstract class BaseOverlayController(
    protected val context: Context,
    protected val emitOverlayEventUseCase: EmitOverlayEventUseCase,
) {
    private var overlayLifecycleOwner: OverlayLifecycleOwner? = null
    private var windowManager = context.getSystemService(Context.WINDOW_SERVICE) as WindowManager
    private var overlayView: ComposeView? = null

    val isOverlayShown: Boolean
        get() = overlayView != null

    enum class SizingBehavior(val layoutParam: Int) {
        WRAP_CONTENT(LayoutParams.WRAP_CONTENT), MATCH_PARENT(LayoutParams.MATCH_PARENT);
    }

    protected var params = LayoutParams(
        LayoutParams.WRAP_CONTENT,
        LayoutParams.WRAP_CONTENT,
        LayoutParams.TYPE_APPLICATION_OVERLAY,
        LayoutParams.FLAG_NOT_FOCUSABLE or LayoutParams.FLAG_LAYOUT_NO_LIMITS or LayoutParams.FLAG_NOT_TOUCH_MODAL or LayoutParams.FLAG_WATCH_OUTSIDE_TOUCH or LayoutParams.FLAG_NOT_TOUCHABLE,
        PixelFormat.TRANSLUCENT
    ).apply {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            layoutInDisplayCutoutMode = LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
            fitInsetsTypes = 0
        }
    }

    /**
     * Abstract method to provide the composable content for this overlay
     */
    @Composable
    abstract fun OverlayContent()

    /**
     * Abstract method to get the overlay type identifier
     */
    abstract fun getOverlayType(): OverlayType

    /**
     * Abstract method to get the preferred sizing behavior for this overlay
     */
    abstract fun getSizingBehavior(): SizingBehavior

    fun showOverlay(
        context: Context,
        isTouchable: Boolean = true,
        centerOnCoordinates: Pair<Int, Int> = Pair(100, 100),
    ) {
        if (overlayView != null) return

        Timber.d("showOverlay called for ${getOverlayType()} with sizingBehavior: ${getSizingBehavior()}")

        params.width = getSizingBehavior().layoutParam
        params.height = getSizingBehavior().layoutParam
        params.flags = createLayoutFlags(params.flags, isTouchable)

        overlayLifecycleOwner = OverlayLifecycleOwner()

        params = params.apply {
            gravity = Gravity.TOP or Gravity.START
            x = centerOnCoordinates.first
            y = centerOnCoordinates.second
        }

        val view = ComposeView(context).apply {
            setViewTreeLifecycleOwner(overlayLifecycleOwner)
            setViewTreeViewModelStoreOwner(overlayLifecycleOwner)
            setViewTreeSavedStateRegistryOwner(overlayLifecycleOwner)

            setContent {
                OverlayContent()
            }

            setOnTouchListener(createTouchListener(this))
        }

        windowManager.addView(view, params)
        overlayView = view

        overlayLifecycleOwner?.start()

        emitOverlayEventUseCase.tryEmit(OverlayEvent.OverlayShown(getOverlayType()))
    }

    fun removeOverlay() {
        overlayView?.let {
            windowManager.removeView(it)
            overlayLifecycleOwner?.destroy()
            overlayView = null
            overlayLifecycleOwner = null
            emitOverlayEventUseCase.tryEmit(OverlayEvent.OverlayHidden(getOverlayType()))
        }
    }

    private fun createTouchListener(view: View): OverlayTouchListener {
        return OverlayTouchListener(onMove = { deltaX, deltaY ->
            params = params.apply {
                x += deltaX.toInt()
                y += deltaY.toInt()
            }
            windowManager.updateViewLayout(view, params)
            emitOverlayEventUseCase.tryEmit(
                OverlayEvent.OverlayMoved(
                    params.x,
                    params.y,
                    params.x + view.width / 2,
                    params.y + view.height / 2,
                    getOverlayType()
                )
            )
        }, onTapInside = {
            Timber.d("${getOverlayType()} overlay tapped")
            emitOverlayEventUseCase.tryEmit(OverlayEvent.OverlayTapped(getOverlayType()))
        }, onTapOutside = {
            Timber.d("${getOverlayType()} overlay outside tapped")
            emitOverlayEventUseCase.tryEmit(OverlayEvent.OutsideTapped(getOverlayType()))
        })
    }

    fun canDrawOverlays(): Boolean {
        return Settings.canDrawOverlays(context)
    }

    fun openOverlayPermissionSettings() {
        val intent = Intent(
            Settings.ACTION_MANAGE_OVERLAY_PERMISSION, "package:${context.packageName}".toUri()
        )
        if (context is Activity) {
            context.startActivityForResult(intent, REQUEST_CODE)
        } else {
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }
        emitOverlayEventUseCase.tryEmit(OverlayEvent.PermissionRequired(getOverlayType()))
    }

    fun setTouchable(isTouchable: Boolean) {
        val flags = createLayoutFlags(params.flags, isTouchable)
        if (params.flags == flags) return

        params.flags = flags
        overlayView?.let {
            windowManager.updateViewLayout(it, params)
            emitOverlayEventUseCase.tryEmit(
                OverlayEvent.TouchModeChanged(
                    isTouchable,
                    getOverlayType()
                )
            )
        }
    }

    private fun createLayoutFlags(currentFlags: Int, isTouchable: Boolean): Int {
        return if (isTouchable) {
            currentFlags and LayoutParams.FLAG_NOT_TOUCHABLE.inv()
        } else {
            currentFlags or LayoutParams.FLAG_NOT_TOUCHABLE
        }
    }

    companion object {
        const val REQUEST_CODE = 12345
    }
}
