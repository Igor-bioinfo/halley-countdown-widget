package com.igor.halleycountdown

import android.appwidget.AppWidgetManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

class CountdownUpdateReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        updateWidgets(context)
    }

    companion object {
        fun updateWidgets(context: Context) {
            val zone = ZoneId.of("Europe/Zagreb")
            val target = LocalDateTime.of(2027, 12, 12, 12, 0).atZone(zone)
            val seconds = Duration.between(java.time.ZonedDateTime.now(zone), target)
                .seconds.coerceAtLeast(0)
            val days = seconds / 86400
            val hours = (seconds % 86400) / 3600
            val minutes = (seconds % 3600) / 60
            val value = String.format(
                Locale.getDefault(), "%d dana\\n%02d:%02d", days, hours, minutes
            )

            val manager = AppWidgetManager.getInstance(context)
            val component = ComponentName(context, CountdownWidget::class.java)
            manager.getAppWidgetIds(component).forEach { id ->
                val views = RemoteViews(context.packageName, R.layout.countdown_widget)
                views.setTextViewText(R.id.countdown_text, value)
                val open = Intent(context, MainActivity::class.java)
                val pending = PendingIntent.getActivity(
                    context, id, open,
                    PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
                )
                views.setOnClickPendingIntent(R.id.countdown_text, pending)
                manager.updateAppWidget(id, views)
            }
        }
    }
}
