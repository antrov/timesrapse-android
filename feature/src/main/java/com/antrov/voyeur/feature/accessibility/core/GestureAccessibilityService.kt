package com.antrov.myokymia.feature.accessibility.core

import android.accessibilityservice.AccessibilityService
import android.accessibilityservice.GestureDescription
import android.graphics.Path
import android.graphics.Rect
import android.os.Handler
import android.os.Looper
import android.view.accessibility.AccessibilityEvent
import timber.log.Timber

class GestureAccessibilityService : AccessibilityService() {


    companion object {

        val isServiceConnected: Boolean get() = instance != null

        // statyczne wywołanie z overlay
        fun simulateTap(x: Float, y: Float) {
            // znajdź instancję serwisu (przechowujemy ją w companion object)
            instance?.let { service ->
                val path = Path().apply {
                    moveTo(x, y)           // punkt
                    lineTo(x + 1f, y)    // ślad 0,1 px – musi istnieć
                }

                val stroke = GestureDescription.StrokeDescription(
                    path,/*startTime*/ 0L,/*duration*/  60L
                )      // 60 ms = „tap”

                val gesture = GestureDescription.Builder().addStroke(stroke).build()

                // ważne: z UI-threada
                Handler(Looper.getMainLooper()).post {
                    service.dispatchGesture(
                        gesture, object : GestureResultCallback() {
                        override fun onCompleted(g: GestureDescription) {
                            Timber.d("OK")
                        }

                        override fun onCancelled(g: GestureDescription) {
                            Timber.w("cancel")
                        }
                    }, null).also {
                        if (!it) {
                            Timber.w("dispatchGesture failed")
                        } else {
                            Timber.d("dispatchGesture succeeded")
                        }
                    }
                }
            }
                ?: Timber.w("GestureAccessibilityService instance is null, cannot simulate tap at x=$x, y=$y")
        }

        @Volatile
        var instance: GestureAccessibilityService? = null
    }

    override fun onServiceConnected() {
        super.onServiceConnected()
        Timber.d("GestureAccessibilityService connected")
        instance = this
    }

    override fun onAccessibilityEvent(event: AccessibilityEvent) {
        Timber.d("onAccessibilityEvent: ${event.eventType} on ${event.source?.viewIdResourceName ?: "<unknown>"}")
        when (event.eventType) {
            AccessibilityEvent.TYPE_VIEW_LONG_CLICKED, AccessibilityEvent.TYPE_VIEW_CONTEXT_CLICKED -> {

                // 1. Identyfikator zdarzenia
                val viewId = event.source?.viewIdResourceName ?: "<unknown>"

                // 2. Współrzędne elementu (Rect w pikselach ekranu)
                val rect = Rect()
                event.source?.getBoundsInScreen(rect)

                // 3. Log / Twoja logika
                Timber.d("LONG-PRESS on $viewId  @ $rect")

                //   …np. wyślij do backendu albo pokaż overlay
            }
        }
    }

    override fun onInterrupt() = Unit
    override fun onDestroy() {
        instance = null
        Timber.d("GestureAccessibilityService destroyed")
        super.onDestroy()
    }


}