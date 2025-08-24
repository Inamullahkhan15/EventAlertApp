package com.codealpha.eventalert

import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.messaging.FirebaseMessaging

class FirebaseRepository {
	private val db: DatabaseReference = FirebaseDatabase.getInstance().getReference("events")

	fun subscribeToCategory(category: Category, enabled: Boolean) {
		val topic = when (category) {
			Category.SEMINARS -> "seminars"
			Category.EXAMS -> "exams"
			Category.FESTS -> "fests"
			Category.NOTICES -> "notices"
		}
		if (enabled) FirebaseMessaging.getInstance().subscribeToTopic(topic)
		else FirebaseMessaging.getInstance().unsubscribeFromTopic(topic)
	}

	// TODO: implement fetching events from Realtime Database
}