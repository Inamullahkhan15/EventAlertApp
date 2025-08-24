package com.codealpha.eventalert

import android.content.Context
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import java.util.concurrent.TimeUnit

class MainViewModel : ViewModel() {
	private val repository = FirebaseRepository()
	private val enabledCategories: MutableSet<Category> = mutableSetOf(
		Category.SEMINARS, Category.EXAMS, Category.FESTS, Category.NOTICES
	)

	private val _events = MutableLiveData<List<Event>>(emptyList())
	val events: LiveData<List<Event>> = _events

	fun setCategoryEnabled(category: Category, enabled: Boolean) {
		if (enabled) enabledCategories.add(category) else enabledCategories.remove(category)
		repository.subscribeToCategory(category, enabled)
		refreshMockEvents()
	}

	fun scheduleReminder(context: Context, event: Event) {
		val delayMillis = (event.timestampUtcMillis - System.currentTimeMillis()).coerceAtLeast(0L)
		val data = Data.Builder()
			.putString("event_title", event.title)
			.putString("event_desc", event.description)
			.build()
		val request = OneTimeWorkRequestBuilder<ReminderWorker>()
			.setInputData(data)
			.setInitialDelay(delayMillis, TimeUnit.MILLISECONDS)
			.build()
		WorkManager.getInstance(context).enqueue(request)
	}

	init {
		// Subscribe to defaults
		enabledCategories.forEach { repository.subscribeToCategory(it, true) }
		refreshMockEvents()
	}

	private fun refreshMockEvents() {
		val now = System.currentTimeMillis()
		val all = listOf(
			Event("1", "AI Seminar", "Intro to ML", now + 60_000, Category.SEMINARS),
			Event("2", "Math Exam", "Algebra II", now + 120_000, Category.EXAMS),
			Event("3", "Spring Fest", "Cultural Night", now + 180_000, Category.FESTS),
			Event("4", "Notice", "Library closed", now + 240_000, Category.NOTICES)
		)
		_events.postValue(all.filter { enabledCategories.contains(it.category) })
	}
}