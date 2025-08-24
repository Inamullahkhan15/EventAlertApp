package com.example.collegealertapp

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class Event(
    val id: String = "",
    val title: String = "",
    val description: String = "",
    val category: String = "",
    val timeStamps: Long = 0L,
    val imageUrl: String = "",
    val location: String = "",
    val priority: String = "normal", // low, normal, high, urgent
    val createdBy: String = "",
    val createdByName: String = "",
    val attendees: List<String> = emptyList(),
    val maxAttendees: Int = 0,
    val isActive: Boolean = true,
    val reactions: Map<String, String> = emptyMap(), // userId to reaction type
    val comments: List<Comment> = emptyList(),
    val tags: List<String> = emptyList(),
    val reminderTime: Long = 0L,
    val isRecurring: Boolean = false,
    val recurringPattern: String = "", // daily, weekly, monthly
    val endDate: Long = 0L
) : Parcelable

@Parcelize
data class Comment(
    val id: String = "",
    val userId: String = "",
    val userName: String = "",
    val text: String = "",
    val timestamp: Long = 0L
) : Parcelable

enum class EventPriority(val displayName: String, val color: Int) {
    LOW("Low", 0xFF4CAF50.toInt()),
    NORMAL("Normal", 0xFF2196F3.toInt()),
    HIGH("High", 0xFFFF9800.toInt()),
    URGENT("Urgent", 0xFFF44336.toInt())
}

enum class EventCategory(val displayName: String, val icon: String) {
    EXAM("Exam", "📝"),
    FEST("Festival", "🎉"),
    HOLIDAY("Holiday", "🏖️"),
    MEETING("Meeting", "🤝"),
    WORKSHOP("Workshop", "🔧"),
    SPORTS("Sports", "⚽"),
    CULTURAL("Cultural", "🎭"),
    ACADEMIC("Academic", "📚"),
    OTHER("Other", "📌")
}
