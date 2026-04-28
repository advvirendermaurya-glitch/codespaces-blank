package com.example.autodialer

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.MediaPlayer
import android.os.Build
import android.os.IBinder
import android.telephony.PhoneStateListener
import android.telephony.TelephonyManager
import androidx.core.app.NotificationCompat
import java.io.File

class DialerService : Service() {

    private lateinit var telephonyManager: TelephonyManager
    private var phoneNumbers: MutableList<String> = mutableListOf()
    private var currentIndex = 0
    private var isRunning = false
    private var mediaPlayer: MediaPlayer? = null
    private var messageFilePath: String = ""
    private var phoneStateListener: PhoneStateListener? = null

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        val phoneNumbersFilePath = intent?.getStringExtra("phone_numbers_file") ?: return START_NOT_STICKY
        messageFilePath = intent.getStringExtra("message_file") ?: return START_NOT_STICKY

        createNotificationChannel()
        startForeground(NOTIFICATION_ID, createNotification("Initializing dialer..."))

        telephonyManager = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager

        // Load phone numbers from file
        if (loadPhoneNumbers(phoneNumbersFilePath)) {
            isRunning = true
            setupPhoneStateListener()
            dialNextNumber()
        } else {
            stopSelf()
            return START_NOT_STICKY
        }

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Auto Dialer",
                NotificationManager.IMPORTANCE_LOW
            )
            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    private fun createNotification(text: String): Notification {
        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setContentTitle("Auto Dialer")
            .setContentText(text)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .build()
    }

    private fun loadPhoneNumbers(filePath: String): Boolean {
        return try {
            val file = File(filePath)
            if (!file.exists()) {
                android.util.Log.e(TAG, "File not found: $filePath")
                return false
            }

            phoneNumbers = file.readLines()
                .map { it.trim() }
                .filter { it.isNotEmpty() && it.matches(Regex("[0-9+()-\\s]+")) }
                .toMutableList()

            android.util.Log.d(TAG, "Loaded ${phoneNumbers.size} phone numbers")
            phoneNumbers.isNotEmpty()
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error loading phone numbers", e)
            false
        }
    }

    private fun setupPhoneStateListener() {
        phoneStateListener = object : PhoneStateListener() {
            override fun onCallStateChanged(state: Int, incomingNumber: String?) {
                when (state) {
                    TelephonyManager.CALL_STATE_IDLE -> {
                        // Call ended, wait a moment and dial next
                        Thread {
                            Thread.sleep(2000)
                            if (isRunning) {
                                dialNextNumber()
                            }
                        }.start()
                    }
                    TelephonyManager.CALL_STATE_OFFHOOK -> {
                        // Call is active, play the message
                        playMessage()
                    }
                    TelephonyManager.CALL_STATE_RINGING -> {
                        // Incoming call or outgoing call ringing
                    }
                }
            }
        }

        telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_CALL_STATE)
    }

    private fun dialNextNumber() {
        if (!isRunning || currentIndex >= phoneNumbers.size) {
            if (currentIndex >= phoneNumbers.size) {
                stopSelf()
            }
            return
        }

        val phoneNumber = phoneNumbers[currentIndex]
        currentIndex++

        try {
            val intent = Intent(Intent.ACTION_CALL).apply {
                data = android.net.Uri.parse("tel:$phoneNumber")
            }
            startActivity(intent)

            updateNotification("Dialing $phoneNumber (${currentIndex}/${phoneNumbers.size})")
            android.util.Log.d(TAG, "Dialing $phoneNumber")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error dialing number", e)
            // Try next number
            Thread {
                Thread.sleep(1000)
                if (isRunning) {
                    dialNextNumber()
                }
            }.start()
        }
    }

    private fun playMessage() {
        try {
            val file = File(messageFilePath)
            if (!file.exists()) {
                android.util.Log.e(TAG, "Message file not found: $messageFilePath")
                return
            }

            mediaPlayer?.release()
            mediaPlayer = MediaPlayer().apply {
                setDataSource(messageFilePath)
                setOnPreparedListener { mp ->
                    mp.start()
                    android.util.Log.d(TAG, "Playing message")
                }
                setOnCompletionListener {
                    android.util.Log.d(TAG, "Message playback completed")
                    endCall()
                }
                setOnErrorListener { mp, what, extra ->
                    android.util.Log.e(TAG, "MediaPlayer error: $what, $extra")
                    endCall()
                    true
                }
                prepareAsync()
            }
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error playing message", e)
            endCall()
        }
    }

    private fun endCall() {
        try {
            val telephonyService = getSystemService(Context.TELEPHONY_SERVICE) as TelephonyManager
            val disconnectMethod = TelephonyManager::class.java.getDeclaredMethod("endCall")
            disconnectMethod.invoke(telephonyService)
            android.util.Log.d(TAG, "Call ended")
        } catch (e: Exception) {
            android.util.Log.e(TAG, "Error ending call", e)
        }
    }

    private fun updateNotification(text: String) {
        val notificationManager = getSystemService(NotificationManager::class.java)
        notificationManager.notify(NOTIFICATION_ID, createNotification(text))
    }

    override fun onDestroy() {
        super.onDestroy()
        isRunning = false
        mediaPlayer?.release()
        mediaPlayer = null
        if (phoneStateListener != null) {
            telephonyManager.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    companion object {
        private const val TAG = "DialerService"
        private const val CHANNEL_ID = "auto_dialer_channel"
        private const val NOTIFICATION_ID = 1
    }
}
