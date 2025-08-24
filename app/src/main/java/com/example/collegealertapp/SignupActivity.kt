package com.example.collegealertapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.example.collegealertapp.databinding.ActivitySignupBinding
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class SignupActivity : AppCompatActivity() {
    private lateinit var binding: ActivitySignupBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySignupBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupUI()
        setupListeners()
    }

    private fun setupUI() {
        // Set up text change listeners for real-time validation
        binding.emailInput.addTextChangedListener { text ->
            binding.emailLayout.error = if (text.isNullOrEmpty()) null else null
        }

        binding.passwordInput.addTextChangedListener { text ->
            binding.passwordLayout.error = if (text.isNullOrEmpty()) null else null
        }

        binding.confirmPasswordInput.addTextChangedListener { text ->
            binding.confirmPasswordLayout.error = if (text.isNullOrEmpty()) null else null
        }
    }

    private fun setupListeners() {
        binding.signupButton.setOnClickListener {
            performSignup()
        }

        binding.loginLink.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP
            startActivity(intent)
            finish()
        }
    }

    private fun performSignup() {
        val email = binding.emailInput.text.toString().trim()
        val password = binding.passwordInput.text.toString().trim()
        val confirmPassword = binding.confirmPasswordInput.text.toString().trim()
        val role = if (binding.roleSwitch.isChecked) "admin" else "student"

        // Validation
        if (!validateInputs(email, password, confirmPassword)) return

        // Show loading state
        setLoadingState(true)

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    auth.createUserWithEmailAndPassword(email, password).await()
                }

                result.user?.let { user ->
                    val userMap = hashMapOf(
                        "email" to email,
                        "role" to role,
                        "createdAt" to System.currentTimeMillis()
                    )

                    withContext(Dispatchers.IO) {
                        db.collection("users").document(user.uid).set(userMap).await()
                    }

                    showSuccess("Signup successful!")
                    // Small delay to show success message
                    kotlinx.coroutines.delay(1000)
                    // Navigate directly to appropriate dashboard based on role
                    val intent = when (role) {
                        "admin" -> Intent(this@SignupActivity, AdminDashboard::class.java)
                        "student" -> Intent(this@SignupActivity, StudentHome::class.java)
                        else -> Intent(this@SignupActivity, StudentHome::class.java)
                    }
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
            } catch (e: Exception) {
                showError("Signup failed: ${e.message}")
            } finally {
                setLoadingState(false)
            }
        }
    }

    private fun validateInputs(email: String, password: String, confirmPassword: String): Boolean {
        var isValid = true

        if (email.isEmpty()) {
            binding.emailLayout.error = "Email is required"
            isValid = false
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            binding.emailLayout.error = "Please enter a valid email"
            isValid = false
        }

        if (password.isEmpty()) {
            binding.passwordLayout.error = "Password is required"
            isValid = false
        } else if (password.length < 6) {
            binding.passwordLayout.error = "Password must be at least 6 characters"
            isValid = false
        }

        if (confirmPassword.isEmpty()) {
            binding.confirmPasswordLayout.error = "Please confirm your password"
            isValid = false
        } else if (password != confirmPassword) {
            binding.confirmPasswordLayout.error = "Passwords do not match"
            isValid = false
        }

        return isValid
    }

    private fun setLoadingState(isLoading: Boolean) {
        binding.progressIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.signupButton.isEnabled = !isLoading
        binding.emailInput.isEnabled = !isLoading
        binding.passwordInput.isEnabled = !isLoading
        binding.confirmPasswordInput.isEnabled = !isLoading
        binding.roleSwitch.isEnabled = !isLoading
        binding.loginLink.isEnabled = !isLoading
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(R.color.error))
            .setTextColor(getColor(R.color.on_error))
            .show()
    }

    private fun showSuccess(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(getColor(R.color.success))
            .setTextColor(getColor(R.color.white))
            .show()
    }
}
