package com.eventalert.ui.events

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.eventalert.data.model.Event
import com.eventalert.data.model.EventCategory
import com.eventalert.data.model.EventFilter
import com.eventalert.data.repository.EventRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch
import java.util.*

class EventsViewModel(
    private val eventRepository: EventRepository
) : ViewModel() {
    
    private val _events = MutableStateFlow<List<Event>>(emptyList())
    val events: StateFlow<List<Event>> = _events
    
    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading
    
    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error
    
    private val _selectedFilter = MutableStateFlow(EventFilter.ALL)
    val selectedFilter: StateFlow<EventFilter> = _selectedFilter
    
    private val _selectedCategory = MutableStateFlow<EventCategory?>(null)
    val selectedCategory: StateFlow<EventCategory?> = _selectedCategory
    
    init {
        loadEvents()
    }
    
    fun loadEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                eventRepository.getEvents(_selectedFilter.value)
                    .catch { e ->
                        _error.value = e.message ?: "Failed to load events"
                    }
                    .collect { events ->
                        _events.value = events
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load events"
                _isLoading.value = false
            }
        }
    }
    
    fun setFilter(filter: EventFilter) {
        _selectedFilter.value = filter
        _selectedCategory.value = null
        loadEvents()
    }
    
    fun setCategory(category: EventCategory?) {
        _selectedCategory.value = category
        if (category != null) {
            loadEventsByCategory(category)
        } else {
            loadEvents()
        }
    }
    
    private fun loadEventsByCategory(category: EventCategory) {
        viewModelScope.launch {
            _isLoading.value = true
            _error.value = null
            
            try {
                eventRepository.getEventsByCategory(category)
                    .catch { e ->
                        _error.value = e.message ?: "Failed to load events"
                    }
                    .collect { events ->
                        _events.value = events
                        _isLoading.value = false
                    }
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to load events"
                _isLoading.value = false
            }
        }
    }
    
    fun toggleBookmark(event: Event) {
        viewModelScope.launch {
            try {
                eventRepository.toggleBookmark(event.id, !event.isBookmarked)
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to update bookmark"
            }
        }
    }
    
    fun syncEvents() {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                eventRepository.syncEvents()
                loadEvents()
            } catch (e: Exception) {
                _error.value = e.message ?: "Failed to sync events"
            } finally {
                _isLoading.value = false
            }
        }
    }
    
    fun clearError() {
        _error.value = null
    }
    
    fun getUpcomingEventsCount(): LiveData<Int> {
        val liveData = MutableLiveData<Int>()
        viewModelScope.launch {
            try {
                val count = eventRepository.getUpcomingEventsCount()
                liveData.postValue(count)
            } catch (e: Exception) {
                liveData.postValue(0)
            }
        }
        return liveData
    }
}