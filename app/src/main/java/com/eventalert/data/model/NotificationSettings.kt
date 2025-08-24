package com.eventalert.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "notification_settings")
data class NotificationSettings(
    @PrimaryKey
    val userId: String = "",
    val isEnabled: Boolean = true,
    val seminarNotifications: Boolean = true,
    val examNotifications: Boolean = true,
    val festNotifications: Boolean = true,
    val noticeNotifications: Boolean = true,
    val workshopNotifications: Boolean = true,
    val conferenceNotifications: Boolean = true,
    val sportsNotifications: Boolean = true,
    val culturalNotifications: Boolean = true,
    val reminderTime: Int = 30, // minutes before event
    val quietHoursStart: Int = 22, // 10 PM
    val quietHoursEnd: Int = 8, // 8 AM
    val soundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val ledEnabled: Boolean = true
)