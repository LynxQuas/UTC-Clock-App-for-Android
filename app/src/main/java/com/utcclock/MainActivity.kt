package com.utcclock

import android.app.*
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.IBinder
import android.view.View
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.*

class MainActivity : AppCompatActivity() {

    private lateinit var utcTimeTextView: TextView
    private lateinit var dateTextView: TextView
    private lateinit var toggleButton: MaterialButton
    private lateinit var statusTextView: TextView
    private var isServiceRunning = false

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "utc_clock_channel"
        private const val PREFS_NAME = "UTCClockPrefs"
        private const val SERVICE_RUNNING_KEY = "service_running"
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Initialize views
        utcTimeTextView = findViewById(R.id.utc_time_text)
        dateTextView = findViewById(R.id.date_text)
        toggleButton = findViewById(R.id.toggle_button)
        statusTextView = findViewById(R.id.status_text)

        // Set initial values
        updateDateTime()
        updateButtonText()
        updateStatusText()

        // Check if service is already running
        isServiceRunning = getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(SERVICE_RUNNING_KEY, false)
        updateButtonText()

        // Create notification channel
        createNotificationChannel()

        // Set button click listener
        toggleButton.setOnClickListener {
            toggleUTCClockService()
        }

        // Update time every second
        val timer = Timer()
        timer.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                runOnUiThread {
                    updateDateTime()
                }
            }
        }, 0, 1000)
    }

    private fun updateDateTime() {
        utcTimeTextView.text = getUTCTime()
        dateTextView.text = getUTCDate()
    }

    private fun getUTCTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun getUTCDate(): String {
        val sdf = SimpleDateFormat("MMMM d, yyyy", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun toggleUTCClockService() {
        if (isServiceRunning) {
            stopService(Intent(this, UTCClockService::class.java))
            isServiceRunning = false
        } else {
            startService(Intent(this, UTCClockService::class.java))
            isServiceRunning = true
        }

        // Save state
        getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(SERVICE_RUNNING_KEY, isServiceRunning)
            .apply()

        updateButtonText()
        updateStatusText()
    }

    private fun updateButtonText() {
        toggleButton.text = if (isServiceRunning) "Stop UTC Clock Service" else "Start UTC Clock Service"
    }

    private fun updateStatusText() {
        if (isServiceRunning) {
            statusTextView.text = "Service is running - UTC time is displayed in notification"
            statusTextView.setTextColor(ContextCompat.getColor(this, R.color.success))
            statusTextView.setCompoundDrawablesWithIntrinsicBounds(
                android.R.drawable.ic_media_play, 0, 0, 0
            )
        } else {
            statusTextView.text = "Service stopped - Start service to see UTC time in notification"
            statusTextView.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
            statusTextView.setCompoundDrawablesWithIntrinsicBounds(
                android.R.drawable.ic_dialog_info, 0, 0, 0
            )
        }
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "UTC Clock Service",
                NotificationManager.IMPORTANCE_LOW
            ).apply {
                description = "Shows UTC time in status bar"
                setShowBadge(false)
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        // Optionally stop service when activity is destroyed
        // stopService(Intent(this, UTCClockService::class.java))
    }
}

class UTCClockService : Service() {

    private lateinit var timer: Timer

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startForeground(UTCClockService.NOTIFICATION_ID, createNotification())

        // Update time every second
        timer = Timer()
        timer.scheduleAtFixedRate(object : TimerTask() {
            override fun run() {
                updateNotification()
            }
        }, 0, 1000)

        return START_STICKY
    }

    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    override fun onDestroy() {
        super.onDestroy()
        timer.cancel()

        // Clear the service running state
        getSharedPreferences(UTCClockService.PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(UTCClockService.SERVICE_RUNNING_KEY, false)
            .apply()
    }

    private fun getUTCTime(): String {
        val sdf = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
        sdf.timeZone = TimeZone.getTimeZone("UTC")
        return sdf.format(Date())
    }

    private fun createNotification(): Notification {
        return NotificationCompat.Builder(this, UTCClockService.CHANNEL_ID)
            .setContentTitle("UTC Clock")
            .setContentText("UTC: ${getUTCTime()}")
                          .setSmallIcon(R.drawable.ic_launcher_foreground) // Custom app icon
            .setOngoing(true)
            .setSilent(true)
            .setVisibility(NotificationCompat.VISIBILITY_PUBLIC)
            .build()
    }

    private fun updateNotification() {
        val notification = createNotification()
        val notificationManager = NotificationManagerCompat.from(this)
        notificationManager.notify(UTCClockService.NOTIFICATION_ID, notification)
    }

    companion object {
        private const val NOTIFICATION_ID = 1
        private const val CHANNEL_ID = "utc_clock_channel"
        private const val PREFS_NAME = "UTCClockPrefs"
        private const val SERVICE_RUNNING_KEY = "service_running"
    }
}