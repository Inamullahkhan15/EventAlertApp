package com.eventalert.service

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.eventalert.R
import com.eventalert.ui.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class EventMessagingService : FirebaseMessagingService() {
    
    companion object {
        private const val CHANNEL_ID = "event_notifications"
        private const val CHANNEL_NAME = "Event Notifications"
        private const val CHANNEL_DESCRIPTION = "Notifications for campus events"
    }
    
    override fun onNewToken(token: String) {
        super.onNewToken(token)
        // Send token to your server
        sendRegistrationToServer(token)
    }
    
    override fun onMessageReceived(remoteMessage: RemoteMessage) {
        super.onMessageReceived(remoteMessage)
        
        // Check if message contains a data payload
        remoteMessage.data.isNotEmpty().let {
            // Handle data message
            val eventId = remoteMessage.data["event_id"]
            val eventTitle = remoteMessage.data["event_title"]
            val eventDescription = remoteMessage.data["event_description"]
            
            // Show notification
            showNotification(
                title = remoteMessage.notification?.title ?: eventTitle ?: "New Event",
                messageBody = remoteMessage.notification?.body ?: eventDescription ?: "Check out this new campus event!",
                eventId = eventId
            )
        }
        
        // Check if message contains a notification payload
        remoteMessage.notification?.let {
            showNotification(
                title = it.title ?: "New Event",
                messageBody = it.body ?: "Check out this new campus event!",
                eventId = null
            )
        }
    }
    
    private fun showNotification(title: String, messageBody: String, eventId: String?) {
        createNotificationChannel()
        
        val intent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            eventId?.let { putExtra("event_id", it) }
        }
        
        val pendingIntent = PendingIntent.getActivity(
            this, 0, intent,
            PendingIntent.FLAG_ONE_SHOT or PendingIntent.FLAG_IMMUTABLE
        )
        
        val defaultSoundUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
        val notificationBuilder = NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_notification)
            .setContentTitle(title)
            .setContentText(messageBody)
            .setAutoCancel(true)
            .setSound(defaultSoundUri)
            .setVibrate(longArrayOf(1000, 1000, 1000, 1000, 1000))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
        
        val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.notify(0, notificationBuilder.build())
    }
    
    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                enableLights(true)
            }
            
            val notificationManager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
    
    private fun sendRegistrationToServer(token: String) {
        // TODO: Implement this method to send token to your app server
        // This is where you would typically send the FCM token to your backend
        // so it can send notifications to this specific device
    }
}