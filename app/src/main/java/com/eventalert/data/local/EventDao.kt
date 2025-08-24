package com.eventalert.data.local

import androidx.room.*
import com.eventalert.data.model.Event
import com.eventalert.data.model.EventCategory
import kotlinx.coroutines.flow.Flow
import java.util.Date

@Dao
interface EventDao {
    
    @Query("SELECT * FROM events ORDER BY startDate ASC")
    fun getAllEvents(): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE startDate >= :currentDate ORDER BY startDate ASC")
    fun getUpcomingEvents(currentDate: Date): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE DATE(startDate/1000, 'unixepoch') = DATE(:date/1000, 'unixepoch') ORDER BY startDate ASC")
    fun getEventsForDate(date: Date): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE startDate >= :startDate AND startDate <= :endDate ORDER BY startDate ASC")
    fun getEventsForWeek(startDate: Date, endDate: Date): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE isBookmarked = 1 ORDER BY startDate ASC")
    fun getBookmarkedEvents(): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE category = :category ORDER BY startDate ASC")
    fun getEventsByCategory(category: EventCategory): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE isImportant = 1 ORDER BY startDate ASC")
    fun getImportantEvents(): Flow<List<Event>>
    
    @Query("SELECT * FROM events WHERE id = :eventId")
    suspend fun getEventById(eventId: String): Event?
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvent(event: Event)
    
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEvents(events: List<Event>)
    
    @Update
    suspend fun updateEvent(event: Event)
    
    @Delete
    suspend fun deleteEvent(event: Event)
    
    @Query("DELETE FROM events")
    suspend fun deleteAllEvents()
    
    @Query("UPDATE events SET isBookmarked = :isBookmarked WHERE id = :eventId")
    suspend fun updateBookmarkStatus(eventId: String, isBookmarked: Boolean)
    
    @Query("SELECT COUNT(*) FROM events WHERE startDate >= :currentDate")
    suspend fun getUpcomingEventsCount(currentDate: Date): Int
}