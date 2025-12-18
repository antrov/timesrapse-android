package com.antrov.myokymia.feature.overlay.data

import android.content.SharedPreferences
import com.antrov.myokymia.feature.overlay.domain.OverlayState

class OverlayDataSource(private val sharedPreferences: SharedPreferences) {

    companion object Keys {
        const val OVERLAY_X_KEY = "overlay_x"
        const val OVERLAY_Y_KEY = "overlay_y"
        const val OVERLAY_X_CENTER_KEY = "overlay_x_center"
        const val OVERLAY_Y_CENTER_KEY = "overlay_y_center"
        const val OVERLAY_STATE_KEY = "overlay_state"
    }

    fun saveViewfinderCoordinates(x: Int, y: Int, centerX: Int, centerY: Int) {
        sharedPreferences.edit().apply {
            putInt(Keys.OVERLAY_X_KEY, x)
            putInt(Keys.OVERLAY_Y_KEY, y)
            putInt(Keys.OVERLAY_X_CENTER_KEY, centerX)
            putInt(Keys.OVERLAY_Y_CENTER_KEY, centerY)
            apply()
        }
    }

    fun getViewfinderCoordinates(): Pair<Int, Int>? {
        val x = sharedPreferences.getInt(Keys.OVERLAY_X_KEY, Int.MIN_VALUE)
        val y = sharedPreferences.getInt(Keys.OVERLAY_Y_KEY, Int.MIN_VALUE)
        return if (x != Int.MIN_VALUE && y != Int.MIN_VALUE) Pair(x, y) else null
    }

    fun getViewfinderCenterCoordinates(): Pair<Int, Int>? {
        val centerX = sharedPreferences.getInt(Keys.OVERLAY_X_CENTER_KEY, Int.MIN_VALUE)
        val centerY = sharedPreferences.getInt(Keys.OVERLAY_Y_CENTER_KEY, Int.MIN_VALUE)
        return if (centerX != Int.MIN_VALUE && centerY != Int.MIN_VALUE) Pair(centerX, centerY) else null
    }

    fun saveOverlayState(state: OverlayState) {
        sharedPreferences.edit().apply {
            putString(Keys.OVERLAY_STATE_KEY, state.name)
            apply()
        }
    }

    fun getOverlayState(): OverlayState? {
        val stateName = sharedPreferences.getString(Keys.OVERLAY_STATE_KEY, null)
        return stateName?.let { OverlayState.valueOf(it) }
    }
}
