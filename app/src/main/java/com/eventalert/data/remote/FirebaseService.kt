package com.eventalert.data.remote

import com.eventalert.data.model.Event
import com.eventalert.data.model.NotificationSettings
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import java.util.Date

class FirebaseService {
    
    private val database = FirebaseDatabase.getInstance()
    private val eventsRef = database.getReference("events")
    private val settingsRef = database.getReference("notification_settings")
    private val messaging = FirebaseMessaging.getInstance()
    
    // Events
    fun getEvents(): Flow<List<Event>> = callbackFlow {
        val listener = eventsRef.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val events = mutableListOf<Event>()
                for (childSnapshot in snapshot.children) {
                    childSnapshot.getValue(Event::class.java)?.let { events.add(it) }
                }
                trySend(events)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        })
        
        awaitClose { eventsRef.removeEventListener(listener) }
    }
    
    suspend fun addEvent(event: Event) {
        eventsRef.child(event.id).setValue(event).await()
    }
    
    suspend fun updateEvent(event: Event) {
        eventsRef.child(event.id).setValue(event).await()
    }
    
    suspend fun deleteEvent(eventId: String) {
        eventsRef.child(eventId).removeValue().await()
    }
    
    // Notification Settings
    fun getNotificationSettings(userId: String): Flow<NotificationSettings?> = callbackFlow {
        val listener = settingsRef.child(userId).addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val settings = snapshot.getValue(NotificationSettings::class.java)
                trySend(settings)
            }
            
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        })
        
        awaitClose { settingsRef.child(userId).removeEventListener(listener) }
    }
    
    suspend fun saveNotificationSettings(settings: NotificationSettings) {
        settingsRef.child(settings.userId).setValue(settings).await()
    }
    
    // FCM Token Management
    suspend fun getFCMToken(): String? {
        return try {
            messaging.token.await()
        } catch (e: Exception) {
            null
        }
    }
    
    suspend fun subscribeToTopic(topic: String) {
        try {
            messaging.subscribeToTopic(topic).await()
        } catch (e: Exception) {
            // Handle error
        }
    }
    
    suspend fun unsubscribeFromTopic(topic: String) {
        try {
            messaging.unsubscribeFromTopic(topic).await()
        } catch (e: Exception) {
            // Handle error
        }
    }
    
    // Send notification to topic
    suspend fun sendNotificationToTopic(
        topic: String,
        title: String,
        message: String,
        data: Map<String, String> = emptyMap()
    ) {
        // This would typically be done from a server
        // For demo purposes, we'll just log it
        println("Sending notification to topic: $topic")
        println("Title: $title")
        println("Message: $message")
        println("Data: $data")
    }
}