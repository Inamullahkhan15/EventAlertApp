package com.eventalert.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import kotlinx.parcelize.Parcelize
import android.os.Parcelable
import java.util.Date

@Parcelize
@Entity(tableName = "events")
data class Event(
    @PrimaryKey
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: EventCategory = EventCategory.SEMINAR,
    val startDate: Date = Date(),
    val endDate: Date = Date(),
    val location: String = "",
    val organizer: String = "",
    val imageUrl: String? = null,
    val isImportant: Boolean = false,
    val isBookmarked: Boolean = false,
    val createdAt: Date = Date(),
    val updatedAt: Date = Date()
) : Parcelable

enum class EventCategory(val displayName: String, val emoji: String) {
    SEMINAR("Seminar", "🎓"),
    EXAM("Exam", "📝"),
    FEST("Fest", "🎉"),
    NOTICE("Important Notice", "📢"),
    WORKSHOP("Workshop", "🔧"),
    CONFERENCE("Conference", "🏛️"),
    SPORTS("Sports", "⚽"),
    CULTURAL("Cultural", "🎭")
}

enum class EventFilter {
    ALL,
    UPCOMING,
    TODAY,
    THIS_WEEK,
    BOOKMARKED
}