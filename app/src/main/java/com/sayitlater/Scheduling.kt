package com.sayitlater

import android.app.*
import android.content.*
import android.media.AudioAttributes
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import java.util.concurrent.atomic.AtomicBoolean

private const val ACTIVE_REMINDER_CHANNEL = "active_voice_reminder_v5"

class ReminderScheduler(private val context: Context) {
    private val alarm = context.getSystemService(AlarmManager::class.java)
    fun schedule(reminder: Reminder) {
        if (reminder.scheduledAt <= System.currentTimeMillis()) return
        val pi = pendingIntent(reminder.id)
        if (Build.VERSION.SDK_INT >= 31 && !alarm.canScheduleExactAlarms()) alarm.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.scheduledAt, pi)
        else alarm.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, reminder.scheduledAt, pi)
    }
    fun cancel(id: Long) = alarm.cancel(pendingIntent(id))
    private fun pendingIntent(id: Long) = PendingIntent.getBroadcast(context, id.hashCode(), Intent(context, ReminderReceiver::class.java).putExtra("id", id), PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE)
}

class NotificationManagerHelper(private val context: Context) {
    private val manager = context.getSystemService(NotificationManager::class.java)
    fun channel(reminder: Reminder) {
        if (Build.VERSION.SDK_INT < 26) return
        val sound = Uri.parse(reminder.audioPath)
        if (sound.scheme == ContentResolver.SCHEME_CONTENT) {
            listOf("com.android.systemui", "android").forEach { packageName ->
                runCatching { context.grantUriPermission(packageName, sound, Intent.FLAG_GRANT_READ_URI_PERMISSION) }
            }
        }
        val vibrateEnabled = context.getSharedPreferences("say_it_later", Context.MODE_PRIVATE).getBoolean("vibrate_enabled", true)
        android.util.Log.d("VIBRATE", "channel() vibrateEnabled=$vibrateEnabled id=${reminder.channelId}")
        val attrs = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()
        val importance = if (vibrateEnabled) NotificationManager.IMPORTANCE_HIGH else NotificationManager.IMPORTANCE_DEFAULT
        manager.createNotificationChannel(NotificationChannel(reminder.channelId, reminder.title, importance).apply {
            setSound(sound, attrs)
            enableVibration(vibrateEnabled)
            vibrationPattern = if (vibrateEnabled) longArrayOf(0, 300, 200, 300) else longArrayOf(0)
            description = "Voice reminder for ${reminder.title}"
        })
    }
    fun notification(reminder: Reminder): Notification {
        val openIntent = PendingIntent.getActivity(
            context,
            (reminder.id xor (reminder.id ushr 32)).toInt(),
            Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val replayIntent = Intent(context, ReplayReceiver::class.java)
            .putExtra("audio", reminder.audioPath)
            .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        val replayPendingIntent = PendingIntent.getBroadcast(
            context,
            (reminder.id xor (reminder.id ushr 32)).toInt(),
            replayIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        val vibrateEnabled = context.getSharedPreferences("say_it_later", Context.MODE_PRIVATE).getBoolean("vibrate_enabled", true)
        val builder = if (Build.VERSION.SDK_INT >= 26) Notification.Builder(context, reminder.channelId) else Notification.Builder(context)
        if (vibrateEnabled) {
            if (Build.VERSION.SDK_INT < 26) builder.setVibrate(longArrayOf(0, 300, 200, 300))
        } else {
            builder.setDefaults(0)
            builder.setVibrate(longArrayOf(0))
        }
        return builder
            .setSmallIcon(com.sayitlater.R.drawable.ic_notification)
            .setContentTitle(reminder.title)
            .setContentText("Your voice is ready to hear")
            .setSubText("Say It Later")
            .setContentIntent(openIntent)
            .setShowWhen(true)
            .setWhen(System.currentTimeMillis())
            .setStyle(Notification.BigTextStyle().bigText("Your voice reminder: ${reminder.title}"))
            .addAction(Notification.Action.Builder(android.graphics.drawable.Icon.createWithResource(context, com.sayitlater.R.drawable.ic_notification), "Play", replayPendingIntent).build())
            .setAutoCancel(true)
            .setOngoing(false)
            .setLocalOnly(false)
            .setVisibility(Notification.VISIBILITY_PUBLIC)
            .setCategory(Notification.CATEGORY_REMINDER)
            .setWhen(System.currentTimeMillis())
            .build()
    }
    fun deleteChannel(id: String) { if (Build.VERSION.SDK_INT >= 26) manager.deleteNotificationChannel(id) }
    fun replaceActiveChannel(reminder: Reminder): Reminder {
        if (Build.VERSION.SDK_INT >= 26) {
            val vibrateEnabled = context.getSharedPreferences("say_it_later", Context.MODE_PRIVATE).getBoolean("vibrate_enabled", true)
            android.util.Log.d("VIBRATE", "replaceActiveChannel vibrateEnabled=$vibrateEnabled")
            val channelId = if (vibrateEnabled) ACTIVE_REMINDER_CHANNEL else "${ACTIVE_REMINDER_CHANNEL}_silent"
            val importance = if (vibrateEnabled) NotificationManager.IMPORTANCE_HIGH else NotificationManager.IMPORTANCE_DEFAULT
            manager.createNotificationChannel(NotificationChannel(channelId, "Voice reminders", importance).apply {
                setSound(null, null)
                enableVibration(vibrateEnabled)
                vibrationPattern = if (vibrateEnabled) longArrayOf(0, 300, 200, 300) else longArrayOf(0)
                enableLights(false)
                description = "Say It Later voice reminders"
            })
            android.util.Log.d("VIBRATE", "after create channel $channelId shouldVibrate=${manager.getNotificationChannel(channelId)?.shouldVibrate()} importance=${manager.getNotificationChannel(channelId)?.importance}")
            return reminder.copy(channelId = channelId)
        }
        return reminder.copy(channelId = ACTIVE_REMINDER_CHANNEL)
    }
}

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val id = intent.getLongExtra("id", -1); if (id < 0) return
        val pendingResult = goAsync()
        val finished = AtomicBoolean(false)
        fun finishOnce() { if (finished.compareAndSet(false, true)) pendingResult.finish() }
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            try {
                val reminder = AppContainer.repository.find(id) ?: run { finishOnce(); return@launch }
                if (!reminder.audioPath.startsWith("content://") && !java.io.File(reminder.audioPath).exists()) { finishOnce(); return@launch }
                val notificationHelper = NotificationManagerHelper(context)
                val activeReminder = notificationHelper.replaceActiveChannel(reminder)
                val notification = notificationHelper.notification(activeReminder)
                context.getSystemService(NotificationManager::class.java).notify(10000 + (id % 100000).toInt(), notification)
                playReminderAudio(context, reminder.audioPath) { finishOnce() }
                AppContainer.repository.markPast(id)
                if (AppContainer.repository.find(id) == null) { /* already past */ }
            } catch (_: Exception) {
                finishOnce()
            }
        }
    }
}

private fun playReminderAudio(context: Context, path: String, onDone: () -> Unit) {
    val player = MediaPlayer()
    runCatching {
        player.setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
        if (path.startsWith("content://")) player.setDataSource(context, Uri.parse(path)) else player.setDataSource(path)
        player.setOnCompletionListener { player.release(); onDone() }
        player.setOnErrorListener { _, _, _ -> player.release(); onDone(); true }
        player.prepare()
        player.start()
    }.onFailure {
        player.release()
        onDone()
    }
}

object ReplayPlayerHolder {
    @Volatile var player: MediaPlayer? = null
    @Synchronized fun stopExisting() {
        player?.let { runCatching { if (it.isPlaying) it.stop(); it.release() } }
        player = null
    }
}
class ReplayReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val path = intent.getStringExtra("audio") ?: return
        synchronized(ReplayPlayerHolder) {
            ReplayPlayerHolder.stopExisting()
            runCatching {
                MediaPlayer().apply {
                    if (path.startsWith("content://")) setDataSource(context, Uri.parse(path)) else setDataSource(path)
                    setAudioAttributes(AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build())
                    setOnCompletionListener { release(); synchronized(ReplayPlayerHolder) { if (ReplayPlayerHolder.player === this) ReplayPlayerHolder.player = null } }
                    setOnErrorListener { _, _, _ -> release(); synchronized(ReplayPlayerHolder) { if (ReplayPlayerHolder.player === this) ReplayPlayerHolder.player = null }; true }
                    prepare()
                    start()
                    ReplayPlayerHolder.player = this
                }
            }
        }
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        kotlinx.coroutines.CoroutineScope(kotlinx.coroutines.Dispatchers.IO).launch {
            AppContainer.repository.reminders.first().filter { it.scheduledAt > System.currentTimeMillis() }.forEach { AppContainer.scheduler.schedule(it) }
        }
    }
}
