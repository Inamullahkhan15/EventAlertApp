package com.example.collegealertapp

import android.content.Context
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.cardview.widget.CardView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.google.android.material.chip.Chip
import com.google.android.material.chip.ChipGroup
import java.text.SimpleDateFormat
import java.util.*

class EventAdapter(
    private val events: List<Event>,
    private val onEventClick: ((Event) -> Unit)? = null,
    private val onAttendClick: ((Event) -> Unit)? = null,
    private val onShareClick: ((Event) -> Unit)? = null
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {

    class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val cardView: CardView = itemView.findViewById(R.id.eventCard)
        val eventImage: ImageView = itemView.findViewById(R.id.eventImage)
        val title: TextView = itemView.findViewById(R.id.eventTitle)
        val description: TextView = itemView.findViewById(R.id.eventDescription)
        val category: TextView = itemView.findViewById(R.id.eventCategory)
        val date: TextView = itemView.findViewById(R.id.eventDate)
        val time: TextView = itemView.findViewById(R.id.eventTime)
        val location: TextView = itemView.findViewById(R.id.eventLocation)
        val priorityChip: Chip = itemView.findViewById(R.id.priorityChip)
        val attendButton: TextView = itemView.findViewById(R.id.attendButton)
        val shareButton: TextView = itemView.findViewById(R.id.shareButton)
        val attendeesCount: TextView = itemView.findViewById(R.id.attendeesCount)
        val reactionsGroup: ChipGroup = itemView.findViewById(R.id.reactionsGroup)
        val createdBy: TextView = itemView.findViewById(R.id.createdBy)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_event, parent, false)
        return EventViewHolder(view)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        val event = events[position]
        val context = holder.itemView.context

        // Set basic event information
        holder.title.text = event.title
        holder.description.text = event.description
        holder.category.text = getCategoryDisplayName(event.category)
        holder.location.text = event.location.ifEmpty { "No location specified" }
        holder.createdBy.text = "By ${event.createdByName.ifEmpty { "Unknown" }}"

        // Set date and time
        val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        val timeFormat = SimpleDateFormat("hh:mm a", Locale.getDefault())
        holder.date.text = dateFormat.format(Date(event.timeStamps))
        holder.time.text = timeFormat.format(Date(event.timeStamps))

        // Load event image
        if (event.imageUrl.isNotEmpty()) {
            holder.eventImage.visibility = View.VISIBLE
            Glide.with(context)
                .load(event.imageUrl)
                .placeholder(R.drawable.placeholder_event)
                .error(R.drawable.placeholder_event)
                .centerCrop()
                .into(holder.eventImage)
        } else {
            holder.eventImage.visibility = View.GONE
        }

        // Set priority chip
        setupPriorityChip(holder.priorityChip, event.priority, context)

        // Set attendees count
        val attendeesText = if (event.maxAttendees > 0) {
            "${event.attendees.size}/${event.maxAttendees} attending"
        } else {
            "${event.attendees.size} attending"
        }
        holder.attendeesCount.text = attendeesText

        // Setup reactions
        setupReactions(holder.reactionsGroup, event.reactions, context)

        // Setup click listeners
        holder.cardView.setOnClickListener {
            onEventClick?.invoke(event)
        }

        holder.attendButton.setOnClickListener {
            onAttendClick?.invoke(event)
        }

        holder.shareButton.setOnClickListener {
            onShareClick?.invoke(event)
        }

        // Update attend button state
        updateAttendButton(holder.attendButton, event)
    }

    override fun getItemCount(): Int = events.size

    private fun setupPriorityChip(chip: Chip, priority: String, context: Context) {
        val priorityInfo = when (priority.lowercase()) {
            "low" -> Triple("Low", R.color.priority_low, R.color.white)
            "high" -> Triple("High", R.color.priority_high, R.color.white)
            "urgent" -> Triple("Urgent", R.color.priority_urgent, R.color.white)
            else -> Triple("Normal", R.color.priority_normal, R.color.white)
        }

        chip.text = priorityInfo.first
        chip.chipBackgroundColor = ContextCompat.getColorStateList(context, priorityInfo.second)
        chip.setTextColor(ContextCompat.getColor(context, priorityInfo.third))
    }

    private fun setupReactions(chipGroup: ChipGroup, reactions: Map<String, String>, context: Context) {
        chipGroup.removeAllViews()
        
        val reactionCounts = reactions.values.groupingBy { it }.eachCount()
        
        reactionCounts.forEach { (reaction, count) ->
            val chip = Chip(context).apply {
                text = "$reaction $count"
                isCheckable = false
                chipBackgroundColor = ContextCompat.getColorStateList(context, R.color.surface_variant)
                setTextColor(ContextCompat.getColor(context, R.color.on_surface_variant))
            }
            chipGroup.addView(chip)
        }
    }

    private fun updateAttendButton(button: TextView, event: Event) {
        // This would be updated based on whether the current user is attending
        val isAttending = false // TODO: Get from user preferences
        button.text = if (isAttending) "Leave" else "Attend"
        button.setBackgroundResource(
            if (isAttending) R.drawable.button_outline_secondary
            else R.drawable.button_filled_primary
        )
    }

    private fun getCategoryDisplayName(category: String): String {
        return EventCategory.values().find { it.name.equals(category, ignoreCase = true) }
            ?.displayName ?: category
    }
}
