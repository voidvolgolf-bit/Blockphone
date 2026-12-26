package com.mindlock.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder

class TimerService : Service() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel("mindlock_timer", "MindLock timer", NotificationManager.IMPORTANCE_LOW))
        }
        val notification = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "mindlock_timer") else Notification.Builder(this)
        startForeground(41, notification.setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setContentTitle("MindLock активен").setContentText("Сеанс запланирован или продолжается")
            .setOngoing(true).build())
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Thread {
            while (SessionStore.sessionExists(this)) {
                try { Thread.sleep(1000) } catch (_: InterruptedException) { }
            }
            SessionStore.clear(this)
            stopForeground(true)
            stopSelf()
        }.start()
        return START_STICKY
    }
    override fun onBind(intent: Intent?): IBinder? = null
    companion object {
        fun start(c: Context) {
            val i = Intent(c, TimerService::class.java)
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i) else c.startService(i)
        }
    }
}
