package com.eventalert.data.repository

import com.eventalert.data.local.EventDao
import com.eventalert.data.model.Event
import com.eventalert.data.model.EventCategory
import com.eventalert.data.model.EventFilter
import com.eventalert.data.remote.FirebaseService
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.util.*

class EventRepository(
    private val eventDao: EventDao,
    private val firebaseService: FirebaseService
) {
    
    fun getEvents(filter: EventFilter = EventFilter.ALL): Flow<List<Event>> {
        return when (filter) {
            EventFilter.ALL -> eventDao.getAllEvents()
            EventFilter.UPCOMING -> eventDao.getUpcomingEvents(Date())
            EventFilter.TODAY -> eventDao.getEventsForDate(Date())
            EventFilter.THIS_WEEK -> {
                val calendar = Calendar.getInstance()
                val startOfWeek = calendar.apply {
                    set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
                    set(Calendar.HOUR_OF_DAY, 0)
                    set(Calendar.MINUTE, 0)
                    set(Calendar.SECOND, 0)
                    set(Calendar.MILLISECOND, 0)
                }.time
                
                val endOfWeek = calendar.apply {
                    add(Calendar.WEEK_OF_YEAR, 1)
                    add(Calendar.DAY_OF_WEEK, -1)
                    set(Calendar.HOUR_OF_DAY, 23)
                    set(Calendar.MINUTE, 59)
                    set(Calendar.SECOND, 59)
                }.time
                
                eventDao.getEventsForWeek(startOfWeek, endOfWeek)
            }
            EventFilter.BOOKMARKED -> eventDao.getBookmarkedEvents()
        }
    }
    
    fun getEventsByCategory(category: EventCategory): Flow<List<Event>> {
        return eventDao.getEventsByCategory(category)
    }
    
    fun getImportantEvents(): Flow<List<Event>> {
        return eventDao.getImportantEvents()
    }
    
    suspend fun getEventById(eventId: String): Event? {
        return eventDao.getEventById(eventId)
    }
    
    suspend fun addEvent(event: Event) {
        eventDao.insertEvent(event)
        firebaseService.addEvent(event)
    }
    
    suspend fun updateEvent(event: Event) {
        eventDao.updateEvent(event)
        firebaseService.updateEvent(event)
    }
    
    suspend fun deleteEvent(event: Event) {
        eventDao.deleteEvent(event)
        firebaseService.deleteEvent(event.id)
    }
    
    suspend fun toggleBookmark(eventId: String, isBookmarked: Boolean) {
        eventDao.updateBookmarkStatus(eventId, isBookmarked)
    }
    
    suspend fun syncEvents() {
        try {
            // In a real app, you would fetch from Firebase and sync with local
            // For now, we'll just sync the remote data to local
            firebaseService.getEvents().collect { remoteEvents ->
                eventDao.insertEvents(remoteEvents)
            }
        } catch (e: Exception) {
            // Handle sync error
        }
    }
    
    suspend fun getUpcomingEventsCount(): Int {
        return eventDao.getUpcomingEventsCount(Date())
    }
}