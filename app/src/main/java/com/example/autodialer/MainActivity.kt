package com.example.autodialer

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat

class MainActivity : AppCompatActivity() {

    private lateinit var filePathEditText: EditText
    private lateinit var messageFileEditText: EditText
    private lateinit var startButton: Button
    private lateinit var stopButton: Button
    private lateinit var statusTextView: TextView
    private lateinit var progressBar: ProgressBar

    private val PERMISSION_REQUEST_CODE = 100
    private val REQUIRED_PERMISSIONS = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
        arrayOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_PHONE_STATE,
            Manifest.permission.POST_NOTIFICATIONS
        )
    } else {
        arrayOf(
            Manifest.permission.CALL_PHONE,
            Manifest.permission.READ_EXTERNAL_STORAGE,
            Manifest.permission.READ_PHONE_STATE
        )
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        filePathEditText = findViewById(R.id.filePathEditText)
        messageFileEditText = findViewById(R.id.messageFileEditText)
        startButton = findViewById(R.id.startButton)
        stopButton = findViewById(R.id.stopButton)
        statusTextView = findViewById(R.id.statusTextView)
        progressBar = findViewById(R.id.progressBar)

        // Set default paths (for debugging)
        filePathEditText.setText("/storage/emulated/0/Documents/phone_numbers.txt")
        messageFileEditText.setText("/storage/emulated/0/Documents/message.mp3")

        // Check and request permissions
        checkAndRequestPermissions()

        // Start button click listener
        startButton.setOnClickListener {
            val filePath = filePathEditText.text.toString().trim()
            val messagePath = messageFileEditText.text.toString().trim()

            if (filePath.isEmpty() || messagePath.isEmpty()) {
                Toast.makeText(this, "Please enter both file paths", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            startDialing(filePath, messagePath)
        }

        // Stop button click listener
        stopButton.setOnClickListener {
            stopDialing()
        }
    }

    private fun checkAndRequestPermissions() {
        val missingPermissions = REQUIRED_PERMISSIONS.filter {
            ContextCompat.checkSelfPermission(this, it) != PackageManager.PERMISSION_GRANTED
        }.toTypedArray()

        if (missingPermissions.isNotEmpty()) {
            ActivityCompat.requestPermissions(this, missingPermissions, PERMISSION_REQUEST_CODE)
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST_CODE) {
            val allGranted = grantResults.all { it == PackageManager.PERMISSION_GRANTED }
            if (!allGranted) {
                Toast.makeText(this, "Permissions are required to use this app", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun startDialing(phoneNumbersFilePath: String, messageFilePath: String) {
        statusTextView.text = "Starting dialer service..."
        progressBar.visibility = ProgressBar.VISIBLE

        val intent = Intent(this, DialerService::class.java).apply {
            putExtra("phone_numbers_file", phoneNumbersFilePath)
            putExtra("message_file", messageFilePath)
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(intent)
        } else {
            startService(intent)
        }
    }

    private fun stopDialing() {
        val intent = Intent(this, DialerService::class.java)
        stopService(intent)
        statusTextView.text = "Service stopped"
        progressBar.visibility = ProgressBar.GONE
        Toast.makeText(this, "Dialing stopped", Toast.LENGTH_SHORT).show()
    }
}
