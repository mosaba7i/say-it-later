package com.sayitlater

import android.content.Context
import androidx.room.*
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

@Entity(tableName = "reminders")
data class Reminder(
    val title: String,
    val audioPath: String,
    val scheduledAt: Long,
    val durationMs: Long,
    @PrimaryKey val id: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis(),
    val channelId: String = "voice_reminder_v3_$id",
    val status: String = "UPCOMING"
)

@Dao
interface ReminderDao {
    @Query("SELECT * FROM reminders ORDER BY scheduledAt ASC") fun observeAll(): Flow<List<Reminder>>
    @Query("SELECT * FROM reminders WHERE id = :id") suspend fun find(id: Long): Reminder?
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun save(reminder: Reminder)
    @Query("UPDATE reminders SET title = :title, scheduledAt = :scheduledAt WHERE id = :id") suspend fun update(id: Long, title: String, scheduledAt: Long)
    @Query("UPDATE reminders SET title = :title, scheduledAt = :scheduledAt, status = 'UPCOMING' WHERE id = :id") suspend fun reschedule(id: Long, title: String, scheduledAt: Long)
    @Query("UPDATE reminders SET channelId = :channelId WHERE id = :id") suspend fun updateChannel(id: Long, channelId: String)
    @Query("UPDATE reminders SET status = 'PAST' WHERE id = :id") suspend fun markPast(id: Long)
    @Query("SELECT COUNT(*) FROM reminders WHERE scheduledAt = :time AND status = 'UPCOMING'") suspend fun countAt(time: Long): Int
    @Query("SELECT COUNT(*) FROM reminders WHERE scheduledAt = :time AND status = 'UPCOMING' AND id != :excludeId") suspend fun countAtExcluding(time: Long, excludeId: Long): Int
    @Delete suspend fun delete(reminder: Reminder)
}

@Database(entities = [Reminder::class], version = 1, exportSchema = false)
abstract class SayItLaterDatabase : RoomDatabase() { abstract fun reminders(): ReminderDao }

class ReminderRepository(private val context: Context) {
    private val db = Room.databaseBuilder(context, SayItLaterDatabase::class.java, "say-it-later.db").build()
    val reminders: Flow<List<Reminder>> = db.reminders().observeAll()
    suspend fun save(r: Reminder) = db.reminders().save(r)
    suspend fun update(r: Reminder, title: String, scheduledAt: Long) = db.reminders().update(r.id, title, scheduledAt)
    suspend fun reschedule(r: Reminder, title: String, scheduledAt: Long) = db.reminders().reschedule(r.id, title, scheduledAt)
    suspend fun find(id: Long) = db.reminders().find(id)
    suspend fun hasConflict(time: Long) = db.reminders().countAt(time) > 0
    suspend fun hasConflictExcluding(time: Long, excludeId: Long) = db.reminders().countAtExcluding(time, excludeId) > 0
    suspend fun delete(r: Reminder) { db.reminders().delete(r); if (r.audioPath.startsWith("content://")) context.contentResolver.delete(android.net.Uri.parse(r.audioPath), null, null) else java.io.File(r.audioPath).delete(); NotificationManagerHelper(context).deleteChannel(r.channelId) }
    suspend fun markPast(id: Long) = db.reminders().markPast(id)
    suspend fun migrateNotificationChannels() = withContext(Dispatchers.IO) {
        db.reminders().observeAll().first().filter { !it.channelId.startsWith("voice_reminder_v3_") }.forEach { reminder ->
            val migrated = reminder.copy(channelId = "voice_reminder_v3_${reminder.id}")
            NotificationManagerHelper(context).channel(migrated)
            db.reminders().updateChannel(reminder.id, migrated.channelId)
            NotificationManagerHelper(context).deleteChannel(reminder.channelId)
        }
    }
}

@Suppress("StaticFieldLeak")
object AppContainer { lateinit var repository: ReminderRepository; lateinit var scheduler: ReminderScheduler }
