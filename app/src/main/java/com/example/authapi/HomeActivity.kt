package com.example.authapi

import android.content.Intent
import android.os.Bundle
import android.widget.Button

import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class HomeActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_home)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // ✅ Ambil username dari SharedPreferences
        val sharedPref = getSharedPreferences("AuthPrefs", MODE_PRIVATE)
        val username = sharedPref.getString("username", "User")

        val tvWelcome = findViewById<android.widget.TextView>(R.id.tvWelcome)
        tvWelcome.text = "Welcome, $username!"

//        val btnGoToUserBan = findViewById<Button>(R.id.btnGoToUserBan)
//        btnGoToUserBan.setOnClickListener {
//            val intent = Intent(this, UserBanActivity::class.java)
//            startActivity(intent)
//        }
        // ✅ Tombol Logout
        val btnLogout = findViewById<Button>(R.id.btnLogout)
        btnLogout.setOnClickListener {
            with(sharedPref.edit()) {
                clear() // hapus semua token & data user
                apply()
            }
            val intent = Intent(this, LoginActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            startActivity(intent)
            finish()
        }
        val btnGoToUser = findViewById<Button>(R.id.btnGoToUser)
        btnGoToUser.setOnClickListener {
            val intent = Intent(this, UserActivity::class.java)
            startActivity(intent)
        }
    }
}
