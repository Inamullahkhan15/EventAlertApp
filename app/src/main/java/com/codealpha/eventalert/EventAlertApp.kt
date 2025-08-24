package com.codealpha.eventalert

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import com.google.firebase.FirebaseApp

class EventAlertApp : Application() {
	override fun onCreate() {
		super.onCreate()
		FirebaseApp.initializeApp(this)
		createNotificationChannel()
	}

	private fun createNotificationChannel() {
		if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
			val channel = NotificationChannel(
				NOTIFICATION_CHANNEL_ID,
				"Event Alerts",
				NotificationManager.IMPORTANCE_DEFAULT
			)
			channel.description = "Notifications for campus events"
			val manager = getSystemService(NotificationManager::class.java)
			manager.createNotificationChannel(channel)
		}
	}

	companion object {
		const val NOTIFICATION_CHANNEL_ID = "event_alerts_channel"
	}
}