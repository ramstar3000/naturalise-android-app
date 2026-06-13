package dev.naturalise.quiz

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.content.getSystemService
import dev.naturalise.quiz.notifications.DAILY_REMINDER_CHANNEL_ID

class NaturaliseApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        registerDailyChannel()
    }

    private fun registerDailyChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val mgr = getSystemService<NotificationManager>() ?: return
        val channel = NotificationChannel(
            DAILY_REMINDER_CHANNEL_ID,
            "Daily reminder",
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = "One reminder per day that today's Naturalise set is live."
            setShowBadge(true)
        }
        mgr.createNotificationChannel(channel)
    }
}
