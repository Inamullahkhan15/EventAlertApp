package com.codealpha.eventalert

import android.app.PendingIntent
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class MyFirebaseMessagingService : FirebaseMessagingService() {
	override fun onNewToken(token: String) {
		// TODO: send token to your app server if needed
	}

	override fun onMessageReceived(message: RemoteMessage) {
		val title = message.notification?.title ?: message.data["title"] ?: "Campus Event"
		val body = message.notification?.body ?: message.data["body"] ?: ""

		val intent = Intent(this, MainActivity::class.java).apply {
			flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
		}
		val pendingIntent = PendingIntent.getActivity(
			this, 0, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
		)
		val notification = NotificationCompat.Builder(this, EventAlertApp.NOTIFICATION_CHANNEL_ID)
			.setSmallIcon(android.R.drawable.ic_dialog_info)
			.setContentTitle(title)
			.setContentText(body)
			.setContentIntent(pendingIntent)
			.setAutoCancel(true)
			.build()
		NotificationManagerCompat.from(this).notify((System.currentTimeMillis()%Int.MAX_VALUE).toInt(), notification)
	}
}