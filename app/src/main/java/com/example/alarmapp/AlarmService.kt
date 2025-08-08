package com.example.alarmapp

import android.app.*
import android.content.*
import android.media.*
import android.os.*
import android.webkit.*
import android.widget.*
import androidx.core.app.NotificationCompat

class AlarmService : Service() {

    private var mediaPlayer: MediaPlayer? = null
    private var windowManager: WindowManager? = null
    private var alarmView: AlarmOverlayView? = null

    private val YOUTUBE_URL = "https://www.youtube.com/embed/dQw4w9WgXcQ?autoplay=1"
    private val RADIO_URL = "https://icecast.radiofrance.fr/fip-hifi.aac" // Sample radio stream

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val alarmType = intent?.getStringExtra("ALARM_TYPE") ?: "YOUTUBE"
        showAlarmOverlay(alarmType)
        startForeground(
            1,
            NotificationCompat.Builder(this, "alarm_channel")
                .setContentTitle("Alarm is ringing")
                .setContentText("Tap to open the app and stop the alarm.")
                .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setContentIntent(
                    PendingIntent.getActivity(
                        this, 0,
                        Intent(this, MainActivity::class.java),
                        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                    )
                )
                .build()
        )
        return START_STICKY
    }

    private fun showAlarmOverlay(type: String) {
        // Overlay view to show alarm UI and stop button
        alarmView = AlarmOverlayView(this, type,
            onStop = {
                stopAlarm()
            }
        )
        windowManager = getSystemService(WINDOW_SERVICE) as WindowManager
        val params = WindowManager.LayoutParams(
            WindowManager.LayoutParams.MATCH_PARENT,
            WindowManager.LayoutParams.MATCH_PARENT,
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O)
                WindowManager.LayoutParams.TYPE_APPLICATION_OVERLAY
            else
                WindowManager.LayoutParams.TYPE_PHONE,
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                    WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON or
                    WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN,
            PixelFormat.TRANSLUCENT
        )
        windowManager?.addView(alarmView, params)
        alarmView?.start(type)
    }

    private fun stopAlarm() {
        alarmView?.stop()
        if (alarmView != null) {
            windowManager?.removeView(alarmView)
            alarmView = null
        }
        stopForeground(true)
        stopSelf()
    }

    override fun onDestroy() {
        super.onDestroy()
        stopAlarm()
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "alarm_channel",
                "Alarm Notifications",
                NotificationManager.IMPORTANCE_HIGH
            )
            val manager = getSystemService(NotificationManager::class.java)
            manager.createNotificationChannel(channel)
        }
    }
}
