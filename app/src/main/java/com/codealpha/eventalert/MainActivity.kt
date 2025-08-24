package com.codealpha.eventalert

import android.os.Build
import android.os.Bundle
import android.widget.CheckBox
import androidx.activity.ComponentActivity
import androidx.activity.result.contract.ActivityResultContracts
import androidx.activity.viewModels
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView

class MainActivity : ComponentActivity() {
	private val viewModel: MainViewModel by viewModels()

	private val requestPermissionLauncher = registerForActivityResult(
		ActivityResultContracts.RequestPermission()
	) { }

	override fun onCreate(savedInstanceState: Bundle?) {
		super.onCreate(savedInstanceState)
		setContentView(R.layout.activity_main)

		if (Build.VERSION.SDK_INT >= 33) {
			val granted = ContextCompat.checkSelfPermission(this, android.Manifest.permission.POST_NOTIFICATIONS) == android.content.pm.PackageManager.PERMISSION_GRANTED
			if (!granted) requestPermissionLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
		}

		val checkSeminars = findViewById<CheckBox>(R.id.checkSeminars)
		val checkExams = findViewById<CheckBox>(R.id.checkExams)
		val checkFests = findViewById<CheckBox>(R.id.checkFests)
		val checkNotices = findViewById<CheckBox>(R.id.checkNotices)

		val recycler = findViewById<RecyclerView>(R.id.recyclerEvents)
		recycler.layoutManager = LinearLayoutManager(this)
		val adapter = EventAdapter(
			onReminderClicked = { event -> viewModel.scheduleReminder(this, event) }
		)
		recycler.adapter = adapter

		viewModel.events.observe(this) { events ->
			adapter.submit(events)
		}

		checkSeminars.setOnCheckedChangeListener { _, isChecked ->
			viewModel.setCategoryEnabled(Category.SEMINARS, isChecked)
		}
		checkExams.setOnCheckedChangeListener { _, isChecked ->
			viewModel.setCategoryEnabled(Category.EXAMS, isChecked)
		}
		checkFests.setOnCheckedChangeListener { _, isChecked ->
			viewModel.setCategoryEnabled(Category.FESTS, isChecked)
		}
		checkNotices.setOnCheckedChangeListener { _, isChecked ->
			viewModel.setCategoryEnabled(Category.NOTICES, isChecked)
		}
	}
}