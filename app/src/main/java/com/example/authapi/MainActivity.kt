package com.example.authapi

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import okhttp3.OkHttpClient
import okhttp3.Request

class MainActivity : AppCompatActivity() {

    private val client = OkHttpClient()
    private lateinit var txtApiResult: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        // Atur padding untuk sistem bar
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Inisialisasi textview
        txtApiResult = findViewById(R.id.txtApiResult)

        // 👉 Long click untuk copy text
        txtApiResult.setOnLongClickListener {
            val textToCopy = txtApiResult.text.toString()
            if (textToCopy.isNotEmpty()) {
                val clipboard = getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                val clip = ClipData.newPlainText("API Result", textToCopy)
                clipboard.setPrimaryClip(clip)
                Toast.makeText(this, "Result copied to clipboard", Toast.LENGTH_SHORT).show()
            }
            true
        }

        // Tombol ke LoginActivity
        val btnGoToLogin = findViewById<Button>(R.id.btnGoToLogin)
        btnGoToLogin.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
        }

        // Tombol Test API
        val btnTestApi = findViewById<Button>(R.id.button)
        btnTestApi.setOnClickListener {
            testApi("http://10.120.254.241:5229/api/test/public")
            // kalau emulator Android Studio: ganti pakai http://10.0.2.2:5229/api/test/public
        }
    }

    private fun testApi(url: String) {
        CoroutineScope(Dispatchers.IO).launch {
            try {
                val request = Request.Builder()
                    .url(url)
                    .build()

                val response = client.newCall(request).execute()
                val responseData = response.body?.string()

                runOnUiThread {
                    txtApiResult.text = responseData ?: "No response"
                }

                Log.d("API_TEST", "Response: $responseData")
            } catch (e: Exception) {
                runOnUiThread {
                    txtApiResult.text = "Error: ${e.message}"
                }
                Log.e("API_TEST", "Error", e)
            }
        }
    }
}
