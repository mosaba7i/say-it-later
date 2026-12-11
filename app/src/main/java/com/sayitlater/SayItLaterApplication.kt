package com.sayitlater

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class SayItLaterApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        AppContainer.repository = ReminderRepository(applicationContext)
        AppContainer.scheduler = ReminderScheduler(applicationContext)
        if (android.os.Build.VERSION.SDK_INT >= 26) {
            val prefs = getSharedPreferences("say_it_later", MODE_PRIVATE)
            val vibrateEnabled = prefs.getBoolean("vibrate_enabled", true)
            val nm = getSystemService(android.app.NotificationManager::class.java)
            val channelId = if (vibrateEnabled) "active_voice_reminder_v5" else "active_voice_reminder_v5_silent"
            val importance = if (vibrateEnabled) android.app.NotificationManager.IMPORTANCE_HIGH else android.app.NotificationManager.IMPORTANCE_DEFAULT
            nm.createNotificationChannel(android.app.NotificationChannel(channelId, "Voice reminders", importance).apply {
                setSound(null, null)
                enableVibration(vibrateEnabled)
                vibrationPattern = if (vibrateEnabled) longArrayOf(0, 300, 200, 300) else longArrayOf(0)
                enableLights(false)
                description = "Say It Later voice reminders"
            })
        }
        CoroutineScope(SupervisorJob() + Dispatchers.IO).launch {
            AppContainer.repository.migrateNotificationChannels()
        }
    }
}
