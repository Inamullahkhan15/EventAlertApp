package com.codealpha.eventalert

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class EventAdapter(
	private val onReminderClicked: (Event) -> Unit
) : RecyclerView.Adapter<EventAdapter.EventViewHolder>() {
	private val items: MutableList<Event> = mutableListOf()

	fun submit(events: List<Event>) {
		items.clear()
		items.addAll(events)
		notifyDataSetChanged()
	}

	override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EventViewHolder {
		val view = LayoutInflater.from(parent.context).inflate(R.layout.item_event, parent, false)
		return EventViewHolder(view)
	}

	override fun onBindViewHolder(holder: EventViewHolder, position: Int) {
		holder.bind(items[position])
	}

	override fun getItemCount(): Int = items.size

	inner class EventViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
		private val title: TextView = itemView.findViewById(R.id.textTitle)
		private val date: TextView = itemView.findViewById(R.id.textDate)
		private val desc: TextView = itemView.findViewById(R.id.textDesc)
		private val btn: Button = itemView.findViewById(R.id.buttonReminder)

		fun bind(event: Event) {
			title.text = event.title
			date.text = java.text.SimpleDateFormat("MMM d, h:mm a").format(java.util.Date(event.timestampUtcMillis))
			desc.text = event.description
			btn.setOnClickListener { onReminderClicked(event) }
		}
	}
}