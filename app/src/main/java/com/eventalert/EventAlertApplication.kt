package com.eventalert

import android.app.Application
import androidx.room.Room
import com.eventalert.data.local.AppDatabase
import com.eventalert.data.remote.FirebaseService
import com.eventalert.data.repository.EventRepository
import com.eventalert.data.repository.NotificationRepository
import com.jakewharton.threetenabp.AndroidThreeTen

class EventAlertApplication : Application() {
    
    // Database instance
    lateinit var database: AppDatabase
        private set
    
    // Repositories
    lateinit var eventRepository: EventRepository
        private set
    
    lateinit var notificationRepository: NotificationRepository
        private set
    
    // Firebase service
    lateinit var firebaseService: FirebaseService
        private set
    
    override fun onCreate() {
        super.onCreate()
        
        // Initialize date/time library
        AndroidThreeTen.init(this)
        
        // Initialize database
        database = Room.databaseBuilder(
            applicationContext,
            AppDatabase::class.java,
            AppDatabase.DATABASE_NAME
        ).build()
        
        // Initialize Firebase service
        firebaseService = FirebaseService()
        
        // Initialize repositories
        eventRepository = EventRepository(
            database.eventDao(),
            firebaseService
        )
        
        notificationRepository = NotificationRepository(
            database.notificationSettingsDao(),
            firebaseService
        )
    }
}