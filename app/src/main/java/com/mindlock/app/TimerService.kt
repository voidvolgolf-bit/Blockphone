package com.mindlock.app

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class TimerService : Service() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= 26) {
            val nm = getSystemService(NotificationManager::class.java)
            nm.createNotificationChannel(NotificationChannel("mindlock_timer", "MindLock", NotificationManager.IMPORTANCE_LOW))
        }
        startForeground(41, buildNotification())
    }
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Thread {
            while (SessionStore.sessionExists(this)) {
                getManager().notify(41, buildNotification())
                try { Thread.sleep(1000) } catch (_: InterruptedException) { }
            }
            SessionStore.clear(this)
            stopForeground(true); stopSelf()
        }.start()
        return START_STICKY
    }
    private fun getManager() = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
    private fun buildNotification(): Notification {
        val now = System.currentTimeMillis()
        val start = SessionStore.startAt(this); val end = SessionStore.endAt(this)
        val title: String; val detail: String
        if (start > now) {
            title = "MindLock • ожидание"
            detail = "Блокировка включится через ${formatRemaining(start - now)}"
        } else {
            title = "MindLock • защита активна"
            val unlockTime = SimpleDateFormat("HH:mm:ss", Locale.getDefault()).format(Date(end))
            detail = "Авторазблокировка в $unlockTime"
        }
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(this, "mindlock_timer") else Notification.Builder(this)
        return builder.setSmallIcon(R.drawable.ic_mindlock_notification).setContentTitle(title).setContentText(detail)
            .setStyle(Notification.BigTextStyle().bigText(detail)).setOngoing(true).setOnlyAlertOnce(true).build()
    }
    private fun formatRemaining(ms: Long): String {
        val total = ms.coerceAtLeast(0L) / 1000L; val h = total / 3600; val m = (total % 3600) / 60; val s = total % 60
        return if (h > 0) String.format(Locale.getDefault(), "%d ч %02d мин", h, m)
            else String.format(Locale.getDefault(), "%02d мин %02d сек", m, s)
    }
    override fun onBind(intent: Intent?): IBinder? = null
    companion object {
        fun start(c: Context) {
            val i = Intent(c, TimerService::class.java)
            if (Build.VERSION.SDK_INT >= 26) c.startForegroundService(i) else c.startService(i)
        }
    }
}
