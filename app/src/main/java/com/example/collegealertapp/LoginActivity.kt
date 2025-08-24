package com.example.collegealertapp

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import com.example.collegealertapp.databinding.ActivityLoginBinding
import com.google.android.material.dialog.MaterialAlertDialogBuilder
import com.google.android.material.snackbar.Snackbar
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var db: FirebaseFirestore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        db = FirebaseFirestore.getInstance()

        setupUI()
        setupListeners()
        checkAutoLogin()
    }

    private fun setupUI() {
        // Set up text change listeners for real-time validation
        binding.emailField.addTextChangedListener { text ->
            binding.emailLayout.error = if (text.isNullOrEmpty()) null else null
        }

        binding.passwordField.addTextChangedListener { text ->
            binding.passwordLayout.error = if (text.isNullOrEmpty()) null else null
        }
    }

    private fun setupListeners() {
        binding.loginButton.setOnClickListener {
            performLogin()
        }

        binding.signupLink.setOnClickListener {
            val intent = Intent(this, SignupActivity::class.java)
            startActivity(intent)
        }

        binding.forgotPasswordLink.setOnClickListener {
            showForgotPasswordDialog()
        }
    }

    private fun performLogin() {
        val email = binding.emailField.text.toString().trim()
        val password = binding.passwordField.text.toString().trim()

        // Validation
        if (!validateInputs(email, password)) return

        // Show loading state
        setLoadingState(true)

        CoroutineScope(Dispatchers.Main).launch {
            try {
                val result = withContext(Dispatchers.IO) {
                    auth.signInWithEmailAndPassword(email, password).await()
                }

                result.user?.let { user ->
                    showSuccess("Login successful! Redirecting...")
                    // Small delay to show success message
                    kotlinx.coroutines.delay(1000)
                    redirectToDashboard(user.uid)
                } ?: run {
                    showError("Login failed: Invalid credentials")
                }
            } catch (e: Exception) {
                showError("Login failed: ${e.message}")
                // Clear password field for security
                binding.passwordField.text?.clear()
            } finally {
                setLoadingState(false)
            }
        }
    }

    private fun validateInputs(email: String, password: String): Boolean {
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

        return isValid
    }

    private fun showForgotPasswordDialog() {
        val emailInput = android.widget.EditText(this).apply {
            hint = "Enter your email"
            inputType = android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS
        }

        MaterialAlertDialogBuilder(this)
            .setTitle("Reset Password")
            .setMessage("Enter your email address to receive a password reset link")
            .setView(emailInput)
            .setPositiveButton("Send") { _, _ ->
                val email = emailInput.text.toString().trim()
                if (email.isNotEmpty()) {
                    resetPassword(email)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun resetPassword(email: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                withContext(Dispatchers.IO) {
                    auth.sendPasswordResetEmail(email).await()
                }
                showSuccess("Password reset email sent to $email")
            } catch (e: Exception) {
                showError("Failed to send reset email: ${e.message}")
            }
        }
    }

    private fun checkAutoLogin() {
        val user = auth.currentUser
        if (user != null) {
            // Show loading state for auto-login
            setLoadingState(true)
            showSuccess("Welcome back! Logging you in...")
            redirectToDashboard(user.uid)
        }
    }

    private fun redirectToDashboard(uid: String) {
        CoroutineScope(Dispatchers.Main).launch {
            try {
                val doc = withContext(Dispatchers.IO) {
                    db.collection("users").document(uid).get().await()
                }

                val role = doc.getString("role") ?: "student"
                val intent = when (role) {
                    "admin" -> Intent(this@LoginActivity, AdminDashboard::class.java)
                    "student" -> Intent(this@LoginActivity, StudentHome::class.java)
                    else -> {
                        showError("Unknown user role")
                        return@launch
                    }
                }

                // Add flags to prevent back navigation to login
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            } catch (e: Exception) {
                showError("Failed to fetch user role: ${e.message}")
            }
        }
    }

    private fun setLoadingState(isLoading: Boolean) {
        binding.progressIndicator.visibility = if (isLoading) View.VISIBLE else View.GONE
        binding.loginButton.isEnabled = !isLoading
        binding.emailField.isEnabled = !isLoading
        binding.passwordField.isEnabled = !isLoading
        binding.signupLink.isEnabled = !isLoading
        binding.forgotPasswordLink.isEnabled = !isLoading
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
