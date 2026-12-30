package com.koala.ai

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Intent
import android.os.Build
import android.os.IBinder

/**
 * Foreground-service scaffold only.
 * A real always-on wake-word engine (e.g. an appropriately licensed on-device model)
 * must be integrated and tested before this service can listen for "Hey Koala".
 */
class WakeWordService : Service() {
    override fun onCreate() {
        super.onCreate()
        val manager = getSystemService(NotificationManager::class.java)
        if (Build.VERSION.SDK_INT >= 26) {
            manager.createNotificationChannel(NotificationChannel(
                "koala_mic", "Koala microphone service", NotificationManager.IMPORTANCE_LOW
            ))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26) {
            Notification.Builder(this, "koala_mic")
                .setContentTitle("Koala voice service")
                .setContentText("Voice service is enabled; wake-word model setup is pending.")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now).build()
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(this).setContentTitle("Koala voice service")
                .setContentText("Wake-word model setup is pending.")
                .setSmallIcon(android.R.drawable.ic_btn_speak_now).build()
        }
        startForeground(21, notification)
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int = START_NOT_STICKY
    override fun onBind(intent: Intent?): IBinder? = null
}
