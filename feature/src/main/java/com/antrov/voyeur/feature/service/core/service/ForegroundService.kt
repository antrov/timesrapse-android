package com.antrov.myokymia.feature.service.core.service

import android.R
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo.FOREGROUND_SERVICE_TYPE_CAMERA
import android.os.IBinder
import androidx.core.app.NotificationCompat
import androidx.core.app.ServiceCompat
import com.antrov.myokymia.feature.accessibility.core.GestureAccessibilityService
import com.antrov.myokymia.feature.overlay.domain.Coordinates
import com.antrov.myokymia.feature.overlay.domain.GetOverlayStateUseCase
import com.antrov.myokymia.feature.overlay.domain.LoadViewfinderOverlayCoordinatesUseCase
import com.antrov.myokymia.feature.overlay.domain.OverlayState
import com.antrov.myokymia.feature.overlay.domain.SaveOverlayCoordinatesUseCase
import com.antrov.myokymia.feature.overlay.domain.SetOverlayStateUseCase
import com.antrov.myokymia.feature.overlay.domain.model.OverlayEvent
import com.antrov.myokymia.feature.overlay.domain.model.OverlayType
import com.antrov.myokymia.feature.overlay.domain.repository.OverlayEventRepository
import com.antrov.myokymia.feature.overlay.domain.usecase.ObserveOverlayEventsUseCase
import com.antrov.myokymia.feature.overlay.ui.manager.OverlayManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import timber.log.Timber
import java.util.concurrent.TimeUnit
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlin.time.DurationUnit
import kotlin.time.toDuration

class ForegroundService : Service() {
    private val overlayManager: OverlayManager = get()
    private val observeOverlayEventsUseCase: ObserveOverlayEventsUseCase = get()
    private val getOverlayStateUseCase: GetOverlayStateUseCase = get()
    private val setOverlayStateUseCase: SetOverlayStateUseCase = get()
    private val loadOverlayCoordinatesUseCase: LoadViewfinderOverlayCoordinatesUseCase = get()
    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private var periodicIsActive = false
    private var serviceStartTime: Long = 0

    override fun onCreate() {
        Timber.d("ForegroundService onCreate called")
        super.onCreate()
        serviceStartTime = System.currentTimeMillis()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        try {
            Timber.d("ForegroundService onStartCommand called with intent: $intent")
            createChannel()
            ServiceCompat.startForeground(
                this,
                SERVICE_ID,
                createNotification(),
                FOREGROUND_SERVICE_TYPE_CAMERA
            )
            setOverlayStateUseCase(OverlayState.PLACING)
            manageOverlay()
        } catch (e: Exception) {
            Timber.e(e, "Error starting foreground service")
        }
        return START_STICKY
    }

    private fun manageOverlay() {
        serviceScope.launch {
            observeOverlayEventsUseCase().collectLatest { event ->
                handleOverlayEvent(event)
            }
        }
        serviceScope.launch {
            getOverlayStateUseCase().collectLatest { state ->
                handleOverlayStateChange(state)
            }
        }
        serviceScope.launch {
            get<OverlayEventRepository>().overlayEvents.collectLatest { event ->
                Timber.d("Overlay Event: $event")
            }
        }
    }

    private fun handleOverlayStateChange(state: OverlayState) {
        Timber.d("Overlay state changed to: $state")
        when (state) {
            OverlayState.PLACING -> {
                overlayManager.showOverlay(OverlayType.BACKGROUND, this)
                overlayManager.showOverlay(OverlayType.VIEWFINDER, this, loadOverlayCoordinatesUseCase().topLeftPair())
                overlayManager.hideOverlay(OverlayType.CONTROLS)
                stopPeriodicWork()
            }
            OverlayState.CAPTURE -> {
                overlayManager.showOverlay(OverlayType.BACKGROUND, this)
                overlayManager.hideOverlay(OverlayType.VIEWFINDER)
                overlayManager.showOverlay(OverlayType.CONTROLS, this)
                startPeriodicWork()
            }
        }
    }

    private fun handleOverlayEvent(event: OverlayEvent) {
        Timber.d("Handling overlay event: $event")
        when (getOverlayStateUseCase().value) {
            OverlayState.PLACING -> {
                if (event.overlayType != OverlayType.VIEWFINDER) return
                when (event) {
                    is OverlayEvent.OverlayMoved -> {
                        Timber.d("Overlay moved to: x=${event.x}, y=${event.y}")
                        // Save new coordinates
                        val saveCoordinatesUC = get<SaveOverlayCoordinatesUseCase>()
                        saveCoordinatesUC.invoke(
                            Coordinates(
                                event.x,
                                event.y,
                                event.centerX,
                                event.centerY
                            )
                        )
                    }
                    is OverlayEvent.OverlayTapped -> {
                        if (!GestureAccessibilityService.isServiceConnected) {
                            Timber.w("Accessibility service not connected, cannot capture")
                            return
                        }
                        setOverlayStateUseCase(OverlayState.CAPTURE)
                    }
                    else -> return
                }
            }
            OverlayState.CAPTURE -> {
                if (event.overlayType != OverlayType.CONTROLS) return
                when (event) {
                    is OverlayEvent.OverlayTapped -> {
                        Timber.d("Controls overlay tapped")
                        setOverlayStateUseCase(OverlayState.PLACING)
                    }
                    else -> return
                }
            }
        }
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun createChannel() {
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Foreground Service Channel",
            NotificationManager.IMPORTANCE_LOW
        )
        channel.setSound(null, null) // wyciszenie dźwięku
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    private fun createNotification(): Notification {
        val elapsedTime = (System.currentTimeMillis() - serviceStartTime) / 1000 // czas w sekundach
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Foreground Service")
            .setContentText("Service is running for $elapsedTime seconds")
            .setSmallIcon(R.drawable.ic_dialog_info)
            .setSilent(true)
            .build()
    }

    private fun startPeriodicWork() {
        periodicIsActive = true
        serviceScope.launch {
            while (isActive && periodicIsActive) {
                performPeriodicTask()
                updateNotification()
                delay(30.seconds.inWholeMilliseconds)
            }
        }
    }

    private fun stopPeriodicWork() {
        periodicIsActive = false
    }

    private fun updateNotification() {
        val notification = createNotification()
        val notificationManager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(SERVICE_ID, notification)
    }

    override fun onDestroy() {
        serviceScope.cancel()
        super.onDestroy()
    }

    private fun performPeriodicTask() {
        // Twoja logika
        val coordsUC = get<LoadViewfinderOverlayCoordinatesUseCase>()
        val coords = coordsUC.invoke()
        Timber.d("Executing periodic task with coordinates: $coords")
        GestureAccessibilityService.simulateTap(coords.centerX.toFloat(), coords.centerY.toFloat())
    }

    companion object {
        private const val CHANNEL_ID = "ForegroundServiceChannel"
        private const val NOTIFICATION_ID = 1
        private const val SERVICE_ID = 44
    }
}
