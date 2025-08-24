package com.example.collegealertapp

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.SearchView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.collegealertapp.databinding.ActivityStudentHomeBinding
import com.google.android.material.bottomsheet.BottomSheetDialog
import com.google.android.material.chip.Chip
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*
import java.text.SimpleDateFormat
import java.util.*
import android.util.Log
import com.example.collegealertapp.AdMobHelper

class StudentHome : AppCompatActivity() {

    private lateinit var binding: ActivityStudentHomeBinding
    private lateinit var dbRef: DatabaseReference
    private lateinit var adapter: EventAdapter
    private lateinit var eventList: ArrayList<Event>
    private var fullEventList: ArrayList<Event> = ArrayList()

    private var selectedCategory = "All"
    private var selectedDate: Long? = null
    private var selectedPriority = "All"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentHomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize data structures first
        dbRef = FirebaseDatabase.getInstance().getReference("events")
        eventList = ArrayList()

        setupToolbar()
        setupRecyclerView()
        setupSearchView()
        setupFilterChips()
        setupFloatingActionButton()
        setupSwipeRefresh()
        setupBannerAd()
        
        loadEvents()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.events)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
    }

    private fun setupRecyclerView() {
        // Ensure eventList is initialized
        if (!::eventList.isInitialized) {
            eventList = ArrayList()
        }
        
        adapter = EventAdapter(
            events = eventList,
            onEventClick = { event -> openEventDetails(event) },
            onAttendClick = { event -> toggleAttendance(event) },
            onShareClick = { event -> shareEvent(event) }
        )

        binding.recyclerViewEvents.apply {
            layoutManager = LinearLayoutManager(this@StudentHome)
            adapter = this@StudentHome.adapter
            addItemDecoration(
                androidx.recyclerview.widget.DividerItemDecoration(
                    this@StudentHome,
                    androidx.recyclerview.widget.DividerItemDecoration.VERTICAL
                )
            )
        }
    }

    private fun setupSearchView() {
        binding.searchView.setOnQueryTextListener(object : SearchView.OnQueryTextListener {
            override fun onQueryTextSubmit(query: String?): Boolean = false

            override fun onQueryTextChange(newText: String?): Boolean {
                applyFilters()
                return true
            }
        })
    }

    private fun setupFilterChips() {
        // Set default selections programmatically
        binding.chipAllCategories.isChecked = true
        binding.chipAllPriority.isChecked = true
        
        // Category filter
        binding.categoryChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<Chip>(checkedIds[0])
                selectedCategory = chip.text.toString()
            } else {
                selectedCategory = "All"
            }
            applyFilters()
        }

        // Priority filter
        binding.priorityChipGroup.setOnCheckedStateChangeListener { group, checkedIds ->
            if (checkedIds.isNotEmpty()) {
                val chip = group.findViewById<Chip>(checkedIds[0])
                selectedPriority = chip.text.toString()
            } else {
                selectedPriority = "All"
            }
            applyFilters()
        }

        // Date filter
        binding.dateFilterChip.setOnClickListener {
            showDatePicker()
        }

        // Clear filters
        binding.clearFiltersChip.setOnClickListener {
            clearAllFilters()
        }
    }

    private fun setupFloatingActionButton() {
        binding.fabAddEvent.setOnClickListener {
            try {
                // Show rewarded ad for premium feature access
                AdMobHelper.showRewardedAd(this,
                    onRewarded = {
                        // User earned reward, show premium feature
                        showEventSuggestionDialog()
                        // Reload rewarded ad
                        AdMobHelper.loadRewardedAd(this)
                    },
                    onAdClosed = {
                        // Ad closed without reward, show regular feature
                        showEventSuggestionDialog()
                    }
                )
            } catch (e: Exception) {
                Log.e("StudentHome", "Failed to show rewarded ad: ${e.message}")
                // Fallback to direct feature access
                showEventSuggestionDialog()
            }
        }
    }

    private fun setupSwipeRefresh() {
        binding.    swipeRefreshLayout.setOnRefreshListener {
            loadEvents()
        }
    }

    private fun setupBannerAd() {
        try {
            // Check if Google Play Services is available
            val googleApiAvailability = com.google.android.gms.common.GoogleApiAvailability.getInstance()
            val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(this)
            
            if (resultCode != com.google.android.gms.common.ConnectionResult.SUCCESS) {
                Log.w("StudentHome", "Google Play Services not available, hiding banner ad")
                binding.adView.visibility = android.view.View.GONE
                return
            }
            
            // Set the ad unit ID from AdMobHelper for consistency
            binding.adView.adUnitId = AdMobHelper.getBannerAdUnitId()
            val adRequest = com.google.android.gms.ads.AdRequest.Builder().build()
            binding.adView.loadAd(adRequest)
        } catch (e: Exception) {
            Log.e("StudentHome", "Failed to load banner ad: ${e.message}")
            // Hide ad view if loading fails
            binding.adView.visibility = android.view.View.GONE
        }
    }

    private fun showDatePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            selectedDate = selection
            binding.dateFilterChip.text = formatDate(selection)
            applyFilters()
        }

        datePicker.show(supportFragmentManager, "DATE_PICKER")
    }

    private fun clearAllFilters() {
        selectedCategory = "All"
        selectedPriority = "All"
        selectedDate = null
        
        binding.categoryChipGroup.clearCheck()
        binding.priorityChipGroup.clearCheck()
        binding.dateFilterChip.text = "Filter by Date"
        binding.searchView.setQuery("", false)
        
        applyFilters()
    }

    private fun loadEvents() {
        try {
            showLoading(true)
            
            // Ensure eventList is initialized
            if (!::eventList.isInitialized) {
                eventList = ArrayList()
            }
            
            dbRef.addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    try {
                        fullEventList.clear()
                        for (eventSnap in snapshot.children) {
                            val event = eventSnap.getValue(Event::class.java)
                            event?.let { 
                                if (it.isActive) {
                                    fullEventList.add(it)
                                }
                            }
                        }
                        applyFilters()
                    } catch (e: Exception) {
                        showError("Error processing events: ${e.message}")
                    } finally {
                        showLoading(false)
                        binding.swipeRefreshLayout.isRefreshing = false
                    }
                }

                override fun onCancelled(error: DatabaseError) {
                    showError("Failed to load events: ${error.message}")
                    showLoading(false)
                    binding.swipeRefreshLayout.isRefreshing = false
                }
            })
        } catch (e: Exception) {
            showError("Failed to initialize events loading: ${e.message}")
            showLoading(false)
            binding.swipeRefreshLayout.isRefreshing = false
        }
    }

    private fun applyFilters() {
        try {
            val keyword = binding.searchView.query.toString().lowercase()
            val filtered = fullEventList.filter { event ->
                val matchesCategory = selectedCategory == "All" || 
                        event.category.equals(selectedCategory, ignoreCase = true)
                val matchesPriority = selectedPriority == "All" || 
                        event.priority.equals(selectedPriority, ignoreCase = true)
                val matchesKeyword = event.title.contains(keyword, ignoreCase = true) ||
                        event.description.contains(keyword, ignoreCase = true) ||
                        event.category.contains(keyword, ignoreCase = true) ||
                        event.location.contains(keyword, ignoreCase = true)
                val matchesDate = selectedDate == null || isSameDay(event.timeStamps, selectedDate!!)
                
                matchesCategory && matchesPriority && matchesKeyword && matchesDate
            }

            // Ensure eventList is initialized
            if (!::eventList.isInitialized) {
                eventList = ArrayList()
            }
            
            eventList.clear()
            eventList.addAll(filtered.sortedByDescending { it.timeStamps })
            adapter?.notifyDataSetChanged()
            
            updateEmptyState()
        } catch (e: Exception) {
            showError("Error applying filters: ${e.message}")
        }
    }

    private fun updateEmptyState() {
        if (eventList.isEmpty()) {
            binding.emptyStateLayout.visibility = View.VISIBLE
            binding.recyclerViewEvents.visibility = View.GONE
        } else {
            binding.emptyStateLayout.visibility = View.GONE
            binding.recyclerViewEvents.visibility = View.VISIBLE
        }
    }

    private fun openEventDetails(event: Event) {
        // TODO: Open event details activity
        showSnackbar("Opening event: ${event.title}")
    }

    private fun toggleAttendance(event: Event) {
        val currentUser = FirebaseAuth.getInstance().currentUser
        if (currentUser == null) {
            showError("Please login to attend events")
            return
        }

        val userId = currentUser.uid
        val attendees = event.attendees.toMutableList()
        
        if (attendees.contains(userId)) {
            attendees.remove(userId)
            showSnackbar("Removed from attending list")
        } else {
            if (event.maxAttendees > 0 && attendees.size >= event.maxAttendees) {
                showError("Event is full")
                return
            }
            attendees.add(userId)
            showSnackbar("Added to attending list")
        }

        // Update the event in Firebase
        val updatedEvent = event.copy(attendees = attendees)
        dbRef.child(event.id).setValue(updatedEvent)
    }

    private fun shareEvent(event: Event) {
        val shareText = """
            ${event.title}
            
            ${event.description}
            
            Date: ${formatDate(event.timeStamps)}
            Location: ${event.location}
            
            Shared from College Alert App
        """.trimIndent()

        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, shareText)
            putExtra(Intent.EXTRA_SUBJECT, event.title)
        }
        startActivity(Intent.createChooser(intent, "Share Event"))
    }

    private fun showEventSuggestionDialog() {
        val dialog = BottomSheetDialog(this)
        val dialogView = layoutInflater.inflate(R.layout.dialog_event_suggestion, null)
        dialog.setContentView(dialogView)
        dialog.show()
    }

    private fun showLoading(show: Boolean) {
        binding.progressIndicator.visibility = if (show) View.VISIBLE else View.GONE
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(ContextCompat.getColor(this, R.color.error))
            .setTextColor(ContextCompat.getColor(this, R.color.on_error))
            .show()
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    private fun isSameDay(eventTime: Long, selectedTime: Long): Boolean {
        val sdf = SimpleDateFormat("yyyyMMdd", Locale.getDefault())
        return sdf.format(Date(eventTime)) == sdf.format(Date(selectedTime))
    }

    private fun formatDate(timestamp: Long): String {
        val sdf = SimpleDateFormat("MMM dd, yyyy", Locale.getDefault())
        return sdf.format(Date(timestamp))
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_student_home, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                // TODO: Open profile activity
                showSnackbar("Profile")
                true
            }
            R.id.action_settings -> {
                // TODO: Open settings activity
                showSnackbar("Settings")
                true
            }
            R.id.action_notifications -> {
                // TODO: Open notifications activity
                showSnackbar("Notifications")
                true
            }
            R.id.action_logout -> {
                FirebaseAuth.getInstance().signOut()
                val intent = Intent(this, LoginActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }
}
