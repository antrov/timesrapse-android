package com.antrov.voyeur.feature.service.core.service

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
import com.antrov.voyeur.feature.accessibility.core.GestureAccessibilityService
import com.antrov.voyeur.feature.agent.domain.LoadOverlayCoordinatesUseCase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import org.koin.android.ext.android.get
import org.koin.core.context.GlobalContext.get
import timber.log.Timber

class ForegroundService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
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
            startPeriodicWork()
        } catch (e: Exception) {
            Timber.e(e, "Error starting foreground service")
        }
        return START_STICKY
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
        serviceScope.launch {
            while (isActive) {
                performPeriodicTask()
                updateNotification() // aktualizacja notyfikacji
                delay(30000) // 30 sekund
            }
        }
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

    private suspend fun performPeriodicTask() {
        // Twoja logika
        val coordsUC = get<LoadOverlayCoordinatesUseCase>()
        val coords = coordsUC.invoke() ?: Pair(0, 0)
        Timber.d("Executing periodic task with coordinates: $coords")
        GestureAccessibilityService.simulateTap(coords.first.toFloat(), coords.second.toFloat())
    }

    companion object {
        private const val CHANNEL_ID = "ForegroundServiceChannel"
        private const val NOTIFICATION_ID = 1
        private const val SERVICE_ID = 44
    }
}
