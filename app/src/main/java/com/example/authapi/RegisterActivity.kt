package com.example.authapi

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import com.example.authapi.service.AuthApiService
import com.example.authapi.service.RegisterRequest
import kotlinx.coroutines.launch

class RegisterActivity : AppCompatActivity() {

    private lateinit var usernameEditText: EditText
    private lateinit var emailEditText: EditText
    private lateinit var passwordEditText: EditText
    private lateinit var loginButton: Button
    private lateinit var createAccountButton: Button
    private lateinit var apiService: AuthApiService

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_register)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initializeViews()
        setupClickListeners()

        apiService = AuthApiService.create()
    }

    private fun initializeViews() {
        usernameEditText = findViewById(R.id.editTextUsername)
        emailEditText = findViewById(R.id.editTextTextEmailAddress)
        passwordEditText = findViewById(R.id.editTextTextPassword)
        loginButton = findViewById(R.id.buttonLogin)
        createAccountButton = findViewById(R.id.buttonCreateAccount)
    }

    private fun setupClickListeners() {
        createAccountButton.setOnClickListener { performRegistration() }

        loginButton.setOnClickListener {
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
    }

    private fun performRegistration() {
        val username = usernameEditText.text.toString().trim()
        val email = emailEditText.text.toString().trim()
        val password = passwordEditText.text.toString().trim()

        if (username.isEmpty()) {
            usernameEditText.error = "Username is required"
            return
        }
        if (email.isEmpty()) {
            emailEditText.error = "Email is required"
            return
        }
        if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            emailEditText.error = "Invalid email format"
            return
        }

        // ✅ Validasi password sesuai aturan ASP.NET Identity
        val passwordRegex =
            Regex("^(?=.*[0-9])(?=.*[a-z])(?=.*[A-Z])(?=.*[!@#\$%^&*(),.?\":{}|<>]).{8,}$")

        if (!passwordRegex.matches(password)) {
            passwordEditText.error =
                "Password must be at least 8 characters,\ninclude uppercase, lowercase, number, and symbol"
            return
        }

        createAccountButton.isEnabled = false
        createAccountButton.text = "Creating Account..."

        lifecycleScope.launch {
            try {
                val response = apiService.register(RegisterRequest(username, email, password))

                if (response.isSuccessful) {
                    val registerResponse = response.body()
                    Toast.makeText(
                        this@RegisterActivity,
                        registerResponse?.message ?: "Registered",
                        Toast.LENGTH_LONG
                    ).show()
                    startActivity(Intent(this@RegisterActivity, LoginActivity::class.java))
                    finish()
                } else {
                    val errorMsg = response.errorBody()?.string()
                    Toast.makeText(
                        this@RegisterActivity,
                        "Registration failed: ${response.code()} - $errorMsg",
                        Toast.LENGTH_LONG
                    ).show()
                }
            } catch (e: Exception) {
                Toast.makeText(
                    this@RegisterActivity,
                    "Network error: ${e.message}",
                    Toast.LENGTH_SHORT
                ).show()
            } finally {
                createAccountButton.isEnabled = true
                createAccountButton.text = "Create Account"
            }
        }
    }
}
