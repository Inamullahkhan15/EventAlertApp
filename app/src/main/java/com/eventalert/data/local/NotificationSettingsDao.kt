package com.eventalert.data.local

import androidx.room.*
import com.eventalert.data.model.NotificationSettings
import kotlinx.coroutines.flow.Flow

@Dao
interface NotificationSettingsDao {
    
    @Query("SELECT * FROM notification_settings WHERE userId = :userId")
    fun getNotificationSettings(userId: String): Flow<NotificationSettings?>
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertNotificationSettings(settings: NotificationSettings)
    
    @Update
    suspend fun updateNotificationSettings(settings: NotificationSettings)
    
    @Delete
    suspend fun deleteNotificationSettings(settings: NotificationSettings)
    
    @Query("DELETE FROM notification_settings WHERE userId = :userId")
    suspend fun deleteNotificationSettingsByUserId(userId: String)
}