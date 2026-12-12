package com.igor.halleycountdown

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.appwidget.AppWidgetManager
import android.content.ComponentName
import android.content.Intent
import android.os.Build
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.widget.RemoteViews
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

class CountdownService : Service() {
    private val handler = Handler(Looper.getMainLooper())
    private val channelId = "halley_countdown_channel"

    private val ticker = object : Runnable {
        override fun run() {
            updateWidgets()
            handler.postDelayed(this, 1000L)
        }
    }

    override fun onCreate() {
        super.onCreate()
        createNotificationChannel()
        startForeground(1, buildNotification())
        handler.post(ticker)
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        updateWidgets()
        return START_STICKY
    }

    private fun updateWidgets() {
        val zone = ZoneId.of("Europe/Zagreb")
        val target = LocalDateTime.of(2027, 12, 12, 12, 0).atZone(zone)
        val seconds = Duration.between(java.time.ZonedDateTime.now(zone), target).seconds.coerceAtLeast(0)
        val days = seconds / 86400
        val hours = (seconds % 86400) / 3600
        val minutes = (seconds % 3600) / 60
        val secs = seconds % 60
        val value = String.format(Locale.getDefault(), "%d dana\n%02d:%02d:%02d", days, hours, minutes, secs)

        val manager = AppWidgetManager.getInstance(this)
        val component = ComponentName(this, CountdownWidget::class.java)
        manager.getAppWidgetIds(component).forEach { id ->
            val views = RemoteViews(packageName, R.layout.countdown_widget)
            views.setTextViewText(R.id.countdown_text, value)
            val open = Intent(this, MainActivity::class.java)
            val pending = PendingIntent.getActivity(
                this, id, open,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            views.setOnClickPendingIntent(R.id.countdown_text, pending)
            manager.updateAppWidget(id, views)
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Halley Countdown", NotificationManager.IMPORTANCE_LOW)
            getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
        }
    }

    private fun buildNotification(): Notification {
        val open = PendingIntent.getActivity(
            this, 0, Intent(this, MainActivity::class.java),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(this, channelId)
        } else {
            Notification.Builder(this)
        }
        return builder
            .setContentTitle("Halley Countdown")
            .setContentText("Odbrojavanje do 12. 12. 2027. u 12:00")
            .setSmallIcon(android.R.drawable.ic_menu_recent_history)
            .setContentIntent(open)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        handler.removeCallbacks(ticker)
        super.onDestroy()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
