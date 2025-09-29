package com.antrov.voyeur.feature.overlay.data

import android.content.SharedPreferences
import com.antrov.voyeur.feature.overlay.domain.OverlayState

class OverlayDataSource(private val sharedPreferences: SharedPreferences) {

    companion object Keys {
        const val OVERLAY_X_KEY = "overlay_x"
        const val OVERLAY_Y_KEY = "overlay_y"
        const val OVERLAY_STATE_KEY = "overlay_state"
    }

    fun saveCoordinates(x: Int, y: Int) {
        sharedPreferences.edit().apply {
            putInt(Keys.OVERLAY_X_KEY, x)
            putInt(Keys.OVERLAY_Y_KEY, y)
            apply()
        }
    }

    fun getCoordinates(): Pair<Int, Int>? {
        val x = sharedPreferences.getInt(Keys.OVERLAY_X_KEY, Int.MIN_VALUE)
        val y = sharedPreferences.getInt(Keys.OVERLAY_Y_KEY, Int.MIN_VALUE)
        return if (x != Int.MIN_VALUE && y != Int.MIN_VALUE) Pair(x, y) else null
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
