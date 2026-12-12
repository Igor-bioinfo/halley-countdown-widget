package com.igor.halleycountdown

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews

class CountdownWidget : AppWidgetProvider() {
    override fun onUpdate(context: Context, manager: AppWidgetManager, ids: IntArray) {
        CountdownScheduler.schedule(context)
        CountdownUpdateReceiver.updateWidgets(context)
    }

    override fun onEnabled(context: Context) {
        CountdownScheduler.schedule(context)
    }

    override fun onDisabled(context: Context) {
        CountdownScheduler.cancel(context)
    }
}
