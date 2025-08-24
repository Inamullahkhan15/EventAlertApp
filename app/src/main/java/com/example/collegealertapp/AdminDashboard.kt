package com.example.collegealertapp

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.widget.addTextChangedListener
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import com.example.collegealertapp.databinding.ActivityAdminDashboardBinding
import com.google.android.material.datepicker.MaterialDatePicker
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.android.material.timepicker.MaterialTimePicker
import com.google.android.material.timepicker.TimeFormat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DatabaseReference
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.storage.FirebaseStorage
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.*
import android.util.Log
import com.example.collegealertapp.AdMobHelper

class AdminDashboard : AppCompatActivity() {

    private lateinit var binding: ActivityAdminDashboardBinding
    private lateinit var dbRef: DatabaseReference
    private lateinit var storageRef: FirebaseStorage
    private lateinit var adapter: EventAdapter
    private lateinit var eventList: ArrayList<Event>
    
    private var selectedImageUri: Uri? = null
    private var selectedDateTime: Long = System.currentTimeMillis()

    private val getContent = registerForActivityResult(ActivityResultContracts.GetContent()) { uri: Uri? ->
        uri?.let {
            selectedImageUri = it
            Glide.with(this)
                .load(it)
                .centerCrop()
                .into(binding.eventImagePreview)
            binding.eventImagePreview.visibility = View.VISIBLE
            binding.addImageButton.text = "Change Image"
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityAdminDashboardBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Initialize data structures first
        dbRef = FirebaseDatabase.getInstance().getReference("events")
        storageRef = FirebaseStorage.getInstance()
        eventList = ArrayList()

        setupToolbar()
        setupRecyclerView()
        setupFormValidation()
        setupDateTimePicker()
        setupImagePicker()
        setupCategorySpinner()
        setupPostEventButton()
        
        loadEvents()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        supportActionBar?.title = getString(R.string.admin_dashboard)
        supportActionBar?.setDisplayHomeAsUpEnabled(false)
    }

    private fun setupRecyclerView() {
        // Ensure eventList is initialized
        if (!::eventList.isInitialized) {
            eventList = ArrayList()
        }
        
        adapter = EventAdapter(
            events = eventList,
            onEventClick = { event -> editEvent(event) },
            onAttendClick = { event -> viewAttendees(event) },
            onShareClick = { event -> shareEvent(event) }
        )

        binding.recentEventsRecyclerView.apply {
            layoutManager = LinearLayoutManager(this@AdminDashboard)
            adapter = this@AdminDashboard.adapter
        }
    }

    private fun setupFormValidation() {
        // Real-time validation
        binding.titleInput.addTextChangedListener { text ->
            binding.titleLayout.error = if (text.isNullOrEmpty()) "Title is required" else null
        }

        binding.descriptionInput.addTextChangedListener { text ->
            binding.descriptionLayout.error = if (text.isNullOrEmpty()) "Description is required" else null
        }

        binding.locationInput.addTextChangedListener { text ->
            binding.locationLayout.error = if (text.isNullOrEmpty()) "Location is required" else null
        }
    }

    private fun setupDateTimePicker() {
        binding.dateTimeButton.setOnClickListener {
            showDateTimePicker()
        }
    }

    private fun setupImagePicker() {
        binding.addImageButton.setOnClickListener {
            getContent.launch("image/*")
        }
    }

    private fun setupCategorySpinner() {
        val categories = EventCategory.values().map { it.displayName }
        val categoryAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, categories)
        categoryAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.categorySpinner.adapter = categoryAdapter

        val priorities = listOf("Low", "Normal", "High", "Urgent")
        val priorityAdapter = android.widget.ArrayAdapter(this, android.R.layout.simple_spinner_item, priorities)
        priorityAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.prioritySpinner.adapter = priorityAdapter
        binding.prioritySpinner.setSelection(1) // Default to Normal
    }

    private fun setupPostEventButton() {
        binding.postEventButton.setOnClickListener {
            postEvent()
        }
    }

    private fun showDateTimePicker() {
        val datePicker = MaterialDatePicker.Builder.datePicker()
            .setTitleText("Select Date")
            .setSelection(MaterialDatePicker.todayInUtcMilliseconds())
            .build()

        datePicker.addOnPositiveButtonClickListener { selection ->
            val timePicker = MaterialTimePicker.Builder()
                .setTimeFormat(TimeFormat.CLOCK_24H)
                .setHour(12)
                .setMinute(0)
                .setTitleText("Select Time")
                .build()

            timePicker.addOnPositiveButtonClickListener {
                val calendar = Calendar.getInstance()
                calendar.timeInMillis = selection
                calendar.set(Calendar.HOUR_OF_DAY, timePicker.hour)
                calendar.set(Calendar.MINUTE, timePicker.minute)
                selectedDateTime = calendar.timeInMillis
                
                val sdf = SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault())
                binding.dateTimeButton.text = sdf.format(Date(selectedDateTime))
            }

            timePicker.show(supportFragmentManager, "TIME_PICKER")
        }

        datePicker.show(supportFragmentManager, "DATE_PICKER")
    }

    private fun loadEvents() {
        try {
            showLoading(true)
            
            // Ensure eventList is initialized
            if (!::eventList.isInitialized) {
                eventList = ArrayList()
            }
            
            dbRef.addValueEventListener(object : com.google.firebase.database.ValueEventListener {
                override fun onDataChange(snapshot: com.google.firebase.database.DataSnapshot) {
                    try {
                        eventList.clear()
                        for (eventSnap in snapshot.children) {
                            val event = eventSnap.getValue(Event::class.java)
                            event?.let { eventList.add(it) }
                        }
                        eventList.sortByDescending { it.timeStamps }
                        adapter?.notifyDataSetChanged()
                        updateStats()
                    } catch (e: Exception) {
                        showError("Error processing events: ${e.message}")
                    } finally {
                        showLoading(false)
                    }
                }

                override fun onCancelled(error: com.google.firebase.database.DatabaseError) {
                    showError("Failed to load events: ${error.message}")
                    showLoading(false)
                }
            })
        } catch (e: Exception) {
            showError("Failed to initialize events loading: ${e.message}")
            showLoading(false)
        }
    }

    private fun updateStats() {
        val totalEvents = eventList.size
        val activeEvents = eventList.count { it.isActive }
        val upcomingEvents = eventList.count { it.timeStamps > System.currentTimeMillis() }
        
        binding.totalEventsText.text = totalEvents.toString()
        binding.activeEventsText.text = activeEvents.toString()
        binding.upcomingEventsText.text = upcomingEvents.toString()
    }

    private fun postEvent() {
        val title = binding.titleInput.text.toString().trim()
        val description = binding.descriptionInput.text.toString().trim()
        val category = binding.categorySpinner.selectedItem.toString()
        val location = binding.locationInput.text.toString().trim()
        val priority = binding.prioritySpinner.selectedItem.toString()
        val maxAttendees = binding.maxAttendeesInput.text.toString().toIntOrNull() ?: 0

        // Validation
        if (!validateForm(title, description, location)) return

        showLoading(true)

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val imageUrl = selectedImageUri?.let { uploadImage(it) } ?: ""
                
                val currentUser = FirebaseAuth.getInstance().currentUser
                val event = Event(
                    id = dbRef.push().key!!,
                    title = title,
                    description = description,
                    category = category,
                    timeStamps = selectedDateTime,
                    imageUrl = imageUrl,
                    location = location,
                    priority = priority.lowercase(),
                    createdBy = currentUser?.uid ?: "",
                    createdByName = currentUser?.displayName ?: "Admin",
                    maxAttendees = maxAttendees
                )

                withContext(Dispatchers.IO) {
                    dbRef.child(event.id).setValue(event).await()
                }

                showSuccess("Event posted successfully!")
                clearForm()
                
                // Show interstitial ad after posting event
                try {
                    AdMobHelper.showInterstitialAd(this as Activity) {
                        // Reload ads after showing
                        AdMobHelper.loadInterstitialAd(this as Context)
                    }
                } catch (e: Exception) {
                    Log.e("AdminDashboard", "Failed to show interstitial ad: ${e.message}")
                }
                
            } catch (e: Exception) {
                showError("Failed to post event: ${e.message}")
            } finally {
                showLoading(false)
            }
        }
    }

    private suspend fun uploadImage(imageUri: Uri): String {
        return withContext(Dispatchers.IO) {
            val fileName = "events/${System.currentTimeMillis()}_${imageUri.lastPathSegment}"
            val imageRef = storageRef.reference.child(fileName)
            imageRef.putFile(imageUri).await()
            imageRef.downloadUrl.await().toString()
        }
    }

    private fun validateForm(title: String, description: String, location: String): Boolean {
        var isValid = true

        if (title.isEmpty()) {
            binding.titleLayout.error = "Title is required"
            isValid = false
        }

        if (description.isEmpty()) {
            binding.descriptionLayout.error = "Description is required"
            isValid = false
        }

        if (location.isEmpty()) {
            binding.locationLayout.error = "Location is required"
            isValid = false
        }

        return isValid
    }

    private fun clearForm() {
        binding.titleInput.text?.clear()
        binding.descriptionInput.text?.clear()
        binding.locationInput.text?.clear()
        binding.maxAttendeesInput.text?.clear()
        binding.categorySpinner.setSelection(0)
        binding.prioritySpinner.setSelection(1) // Normal priority
        binding.eventImagePreview.visibility = View.GONE
        binding.addImageButton.text = "Add Image"
        selectedImageUri = null
        selectedDateTime = System.currentTimeMillis()
        binding.dateTimeButton.text = "Select Date & Time"
    }

    private fun editEvent(event: Event) {
        // TODO: Open event edit activity
        showSnackbar("Edit event: ${event.title}")
    }

    private fun viewAttendees(event: Event) {
        val attendeeList = event.attendees.joinToString("\n") { "• User ID: $it" }
        val message = if (event.attendees.isEmpty()) "No attendees yet" else attendeeList
        
        MaterialAlertDialogBuilder(this)
            .setTitle("Attendees for ${event.title}")
            .setMessage(message)
            .setPositiveButton("OK", null)
            .show()
    }

    private fun shareEvent(event: Event) {
        val shareText = """
            ${event.title}
            
            ${event.description}
            
            Date: ${SimpleDateFormat("MMM dd, yyyy 'at' HH:mm", Locale.getDefault()).format(Date(event.timeStamps))}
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

    private fun showLoading(show: Boolean) {
        binding.progressIndicator.visibility = if (show) View.VISIBLE else View.GONE
        binding.postEventButton.isEnabled = !show
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(ContextCompat.getColor(this, R.color.error))
            .setTextColor(ContextCompat.getColor(this, R.color.on_error))
            .show()
    }

    private fun showSuccess(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(ContextCompat.getColor(this, R.color.success))
            .setTextColor(ContextCompat.getColor(this, R.color.white))
            .show()
    }

    private fun showSnackbar(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT).show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_admin_dashboard, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_analytics -> {
                // TODO: Open analytics activity
                showSnackbar("Analytics")
                true
            }
            R.id.action_manage_users -> {
                // TODO: Open user management activity
                showSnackbar("Manage Users")
                true
            }
            R.id.action_settings -> {
                // TODO: Open settings activity
                showSnackbar("Settings")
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
