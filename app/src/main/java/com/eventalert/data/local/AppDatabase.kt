package com.eventalert.data.local

import androidx.room.*
import com.eventalert.data.model.Event
import com.eventalert.data.model.NotificationSettings
import java.util.Date

@Database(
    entities = [Event::class, NotificationSettings::class],
    version = 1,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    
    abstract fun eventDao(): EventDao
    abstract fun notificationSettingsDao(): NotificationSettingsDao
    
    companion object {
        const val DATABASE_NAME = "event_alert_db"
    }
}

class Converters {
    @TypeConverter
    fun fromTimestamp(value: Long?): Date? {
        return value?.let { Date(it) }
    }
    
    @TypeConverter
    fun dateToTimestamp(date: Date?): Long? {
        return date?.time
    }
}