package com.example.alarmapp

import android.content.*
import android.os.Build
import androidx.core.content.ContextCompat

// BroadcastReceiver to trigger the alarm even if app is closed or phone is locked
class AlarmReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val alarmType = intent.getStringExtra("ALARM_TYPE") ?: "YOUTUBE"
        val serviceIntent = Intent(context, AlarmService::class.java).apply {
            putExtra("ALARM_TYPE", alarmType)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            ContextCompat.startForegroundService(context, serviceIntent)
        } else {
            context.startService(serviceIntent)
        }
    }
}
