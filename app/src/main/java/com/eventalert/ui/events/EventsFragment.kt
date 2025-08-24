package com.eventalert.ui.events

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.eventalert.R
import com.eventalert.databinding.FragmentEventsBinding
import com.eventalert.ui.adapters.EventsAdapter
import com.google.android.material.chip.Chip
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

class EventsFragment : Fragment() {
    
    private var _binding: FragmentEventsBinding? = null
    private val binding get() = _binding!!
    
    private val viewModel: EventsViewModel by viewModels()
    private lateinit var eventsAdapter: EventsAdapter
    
    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentEventsBinding.inflate(inflater, container, false)
        return binding.root
    }
    
    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        
        setupRecyclerView()
        setupChipGroup()
        setupSwipeRefresh()
        observeViewModel()
    }
    
    private fun setupRecyclerView() {
        eventsAdapter = EventsAdapter(
            onEventClick = { event ->
                // Navigate to event details
                // findNavController().navigate(EventsFragmentDirections.actionEventsToEventDetail(event))
            },
            onBookmarkClick = { event ->
                viewModel.toggleBookmark(event)
            }
        )
        
        binding.recyclerViewEvents.apply {
            adapter = eventsAdapter
            layoutManager = LinearLayoutManager(context)
        }
    }
    
    private fun setupChipGroup() {
        // Add filter chips
        val filters = listOf("All", "Today", "This Week", "Upcoming", "Bookmarked")
        filters.forEach { filterText ->
            val chip = Chip(requireContext()).apply {
                text = filterText
                isCheckable = true
                setOnCheckedChangeListener { _, isChecked ->
                    if (isChecked) {
                        // Handle filter selection
                        when (filterText) {
                            "All" -> viewModel.setFilter(com.eventalert.data.model.EventFilter.ALL)
                            "Today" -> viewModel.setFilter(com.eventalert.data.model.EventFilter.TODAY)
                            "This Week" -> viewModel.setFilter(com.eventalert.data.model.EventFilter.THIS_WEEK)
                            "Upcoming" -> viewModel.setFilter(com.eventalert.data.model.EventFilter.UPCOMING)
                            "Bookmarked" -> viewModel.setFilter(com.eventalert.data.model.EventFilter.BOOKMARKED)
                        }
                    }
                }
            }
            binding.chipGroupFilters.addView(chip)
        }
        
        // Select "All" by default
        (binding.chipGroupFilters.getChildAt(0) as? Chip)?.isChecked = true
    }
    
    private fun setupSwipeRefresh() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            viewModel.syncEvents()
        }
    }
    
    private fun observeViewModel() {
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.events.collectLatest { events ->
                eventsAdapter.submitList(events)
                updateEmptyState(events.isEmpty())
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.isLoading.collectLatest { isLoading ->
                binding.swipeRefreshLayout.isRefreshing = isLoading
            }
        }
        
        viewLifecycleOwner.lifecycleScope.launch {
            viewModel.error.collectLatest { error ->
                error?.let {
                    // Show error message
                    // You can use Snackbar or Toast here
                }
            }
        }
    }
    
    private fun updateEmptyState(isEmpty: Boolean) {
        binding.emptyStateGroup.visibility = if (isEmpty) View.VISIBLE else View.GONE
        binding.recyclerViewEvents.visibility = if (isEmpty) View.GONE else View.VISIBLE
    }
    
    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}