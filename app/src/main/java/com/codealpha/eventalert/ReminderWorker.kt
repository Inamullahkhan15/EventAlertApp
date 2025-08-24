package com.codealpha.eventalert

import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.work.Worker
import androidx.work.WorkerParameters

class ReminderWorker(
	appContext: Context,
	params: WorkerParameters
) : Worker(appContext, params) {
	override fun doWork(): Result {
		val title = inputData.getString("event_title") ?: "Event Reminder"
		val desc = inputData.getString("event_desc") ?: ""
		val notification = NotificationCompat.Builder(applicationContext, EventAlertApp.NOTIFICATION_CHANNEL_ID)
			.setSmallIcon(android.R.drawable.ic_dialog_info)
			.setContentTitle(title)
			.setContentText(desc)
			.setPriority(NotificationCompat.PRIORITY_DEFAULT)
			.build()
		NotificationManagerCompat.from(applicationContext).notify((System.currentTimeMillis()%Int.MAX_VALUE).toInt(), notification)
		return Result.success()
	}
}