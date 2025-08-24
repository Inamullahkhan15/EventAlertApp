package com.eventalert.data.repository

import com.eventalert.data.local.NotificationSettingsDao
import com.eventalert.data.model.NotificationSettings
import com.eventalert.data.remote.FirebaseService
import kotlinx.coroutines.flow.Flow

class NotificationRepository(
    private val notificationSettingsDao: NotificationSettingsDao,
    private val firebaseService: FirebaseService
) {
    
    fun getNotificationSettings(userId: String): Flow<NotificationSettings?> {
        return notificationSettingsDao.getNotificationSettings(userId)
    }
    
    suspend fun saveNotificationSettings(settings: NotificationSettings) {
        notificationSettingsDao.insertNotificationSettings(settings)
        firebaseService.saveNotificationSettings(settings)
    }
    
    suspend fun updateNotificationSettings(settings: NotificationSettings) {
        notificationSettingsDao.updateNotificationSettings(settings)
        firebaseService.saveNotificationSettings(settings)
    }
    
    suspend fun getFCMToken(): String? {
        return firebaseService.getFCMToken()
    }
    
    suspend fun subscribeToTopic(topic: String) {
        firebaseService.subscribeToTopic(topic)
    }
    
    suspend fun unsubscribeFromTopic(topic: String) {
        firebaseService.unsubscribeFromTopic(topic)
    }
    
    suspend fun sendNotificationToTopic(
        topic: String,
        title: String,
        message: String,
        data: Map<String, String> = emptyMap()
    ) {
        firebaseService.sendNotificationToTopic(topic, title, message, data)
    }
}