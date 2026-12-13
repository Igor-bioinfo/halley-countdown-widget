package com.igor.halleycountdown

import android.app.Activity
import android.os.Bundle
import android.graphics.Color
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView
import java.time.Duration
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.Locale

class MainActivity : Activity() {
    private lateinit var countdownView: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        CountdownScheduler.schedule(this)
        CountdownUpdateReceiver.updateWidgets(this)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER
            setPadding(dp(24), dp(24), dp(24), dp(24))
            setBackgroundColor(Color.rgb(28, 35, 48))
        }

        val title = TextView(this).apply {
            text = "Halley Countdown"
            textSize = 30f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val subtitle = TextView(this).apply {
            text = "Odbrojavanje do 12. prosinca 2027. u 12:00"
            textSize = 16f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(18), 0, dp(24))
        }
        countdownView = TextView(this).apply {
            textSize = 28f
            setTextColor(Color.WHITE)
            gravity = Gravity.CENTER
        }
        val hint = TextView(this).apply {
            text = "Widget se osvježava približno jednom u minuti.\n\nZa prikaz na početnom zaslonu dodaj widget Halley Countdown."
            textSize = 15f
            setTextColor(Color.LTGRAY)
            gravity = Gravity.CENTER
            setPadding(0, dp(28), 0, 0)
        }

        root.addView(title, matchWrap())
        root.addView(subtitle, matchWrap())
        root.addView(countdownView, matchWrap())
        root.addView(hint, matchWrap())
        setContentView(root)
        updateCountdown()
    }

    override fun onResume() {
        super.onResume()
        if (::countdownView.isInitialized) updateCountdown()
    }

    private fun updateCountdown() {
        val zone = ZoneId.of("Europe/Zagreb")
        val target = LocalDateTime.of(2027, 12, 12, 12, 0).atZone(zone)
        val seconds = Duration.between(java.time.ZonedDateTime.now(zone), target)
            .seconds.coerceAtLeast(0)
        val days = seconds / 86400
        val hours = (seconds % 86400) / 3600
        val minutes = (seconds % 3600) / 60
        countdownView.text = String.format(
            Locale.getDefault(), "%d dana\n%02d sati : %02d min", days, hours, minutes
        )
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()

    private fun matchWrap() = LinearLayout.LayoutParams(
        LinearLayout.LayoutParams.MATCH_PARENT,
        LinearLayout.LayoutParams.WRAP_CONTENT
    )
}
