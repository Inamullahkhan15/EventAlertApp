package com.eventalert.ui.adapters

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.eventalert.R
import com.eventalert.data.model.Event
import com.eventalert.databinding.ItemEventBinding
import java.text.SimpleDateFormat
import java.util.*

class EventsAdapter(
    private val onEventClick: (Event) -> Unit,
    private val onBookmarkClick: (Event) -> Unit
) : ListAdapter<Event, EventsAdapter.EventViewHolder>(EventDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
        val binding = ItemEventBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return EventViewHolder(binding, onEventClick, onBookmarkClick)
    }

    override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class EventViewHolder(
        private val binding: ItemEventBinding,
        private val onEventClick: (Event) -> Unit,
        private val onBookmarkClick: (Event) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        private val dateFormat = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        private val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())

        fun bind(event: Event) {
            binding.apply {
                textEventTitle.text = event.title
                textEventDescription.text = event.description
                textEventLocation.text = event.location
                textEventOrganizer.text = event.organizer
                
                // Format date and time
                val dateText = "${dateFormat.format(event.startDate)} at ${timeFormat.format(event.startDate)}"
                textEventDateTime.text = dateText
                
                // Set category chip
                chipEventCategory.text = "${event.category.emoji} ${event.category.displayName}"
                
                // Set bookmark icon
                buttonBookmark.setImageResource(
                    if (event.isBookmarked) R.drawable.ic_bookmark_filled
                    else R.drawable.ic_bookmark_outline
                )
                
                // Load event image if available
                event.imageUrl?.let { url ->
                    Glide.with(root.context)
                        .load(url)
                        .placeholder(R.drawable.placeholder_event)
                        .error(R.drawable.placeholder_event)
                        .into(imageEvent)
                } ?: run {
                    imageEvent.setImageResource(R.drawable.placeholder_event)
                }
                
                // Set importance indicator
                if (event.isImportant) {
                    indicatorImportant.visibility = android.view.View.VISIBLE
                } else {
                    indicatorImportant.visibility = android.view.View.GONE
                }
                
                // Set click listeners
                root.setOnClickListener { onEventClick(event) }
                buttonBookmark.setOnClickListener { onBookmarkClick(event) }
            }
        }
    }

    private class EventDiffCallback : DiffUtil.ItemCallback<Event>() {
        override fun areItemsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem.id == newItem.id
        }

        override fun areContentsTheSame(oldItem: Event, newItem: Event): Boolean {
            return oldItem == newItem
        }
    }
}