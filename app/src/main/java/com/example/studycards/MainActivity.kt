package com.example.studycards

import android.Manifest
import android.app.DatePickerDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.TimePickerDialog
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.view.Gravity
import android.view.Menu
import android.view.MenuItem
import android.widget.Button
import android.widget.DatePicker
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.TimePicker
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.google.android.material.appbar.MaterialToolbar
import com.google.android.material.card.MaterialCardView
import java.util.Calendar

class MainActivity : AppCompatActivity() {

    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            sendNotification()
        } else {
            Toast.makeText(this, "Notification permission denied", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        val toolbar = findViewById<MaterialToolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        findViewById<MaterialCardView>(R.id.card_animals).setOnClickListener { 
            Toast.makeText(this, "Animals clicked", Toast.LENGTH_SHORT).show() 
        }
        findViewById<MaterialCardView>(R.id.card_plants).setOnClickListener { 
            Toast.makeText(this, "Plants clicked", Toast.LENGTH_SHORT).show() 
        }

        findViewById<Button>(R.id.btn_alert).setOnClickListener { showAlertDialog() }
        findViewById<Button>(R.id.btn_progress).setOnClickListener { showProgressDialog() }
        findViewById<Button>(R.id.btn_date).setOnClickListener { showDatePicker() }
        findViewById<Button>(R.id.btn_time).setOnClickListener { showTimePicker() }
        findViewById<Button>(R.id.btn_notify).setOnClickListener { checkNotificationPermission() }

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                AlertDialog.Builder(this@MainActivity)
                    .setTitle("Exit?")
                    .setMessage("Stay or exit app?")
                    .setPositiveButton("Exit") { _, _ -> finishAffinity() }
                    .setNegativeButton("Stay") { _, _ -> }
                    .show()
            }
        })
    }

    private fun checkNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED -> {
                    sendNotification()
                }
                else -> {
                    requestPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                }
            }
        } else {
            sendNotification()
        }
    }

    private fun sendNotification() {
        val channelId = "study_channel"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(channelId, "Study", NotificationManager.IMPORTANCE_DEFAULT)
            val manager = getSystemService(NotificationManager::class.java)
            manager?.createNotificationChannel(channel)
        }

        val notification = NotificationCompat.Builder(this, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(getString(R.string.notification_title))
            .setContentText(getString(R.string.notification_text))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(this).notify(1, notification)
        } catch (e: SecurityException) {
            Toast.makeText(this, "Permission required for notifications", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_search -> { Toast.makeText(this, "Search", Toast.LENGTH_SHORT).show(); true }
            R.id.menu_settings -> { Toast.makeText(this, "Settings", Toast.LENGTH_SHORT).show(); true }
            R.id.menu_help -> { Toast.makeText(this, "Help", Toast.LENGTH_SHORT).show(); true }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showAlertDialog() {
        AlertDialog.Builder(this)
            .setTitle("Confirm Action")
            .setMessage("Delete this card?")
            .setIcon(android.R.drawable.ic_dialog_alert)
            .setPositiveButton("Yes") { _, _ -> Toast.makeText(this, "Deleted!", Toast.LENGTH_SHORT).show() }
            .setNegativeButton("No") { _, _ -> }
            .show()
    }

    private fun showProgressDialog() {
        val ll = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(50, 50, 50, 50)
        }
        val progressBar = ProgressBar(this, null, android.R.attr.progressBarStyleLarge).apply {
            isIndeterminate = true
        }
        val tv = TextView(this).apply {
            text = "Loading study cards..."
            textSize = 18f
            setPadding(30, 0, 0, 0)
        }
        ll.addView(progressBar)
        ll.addView(tv)

        AlertDialog.Builder(this).setView(ll).setCancelable(true).show()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(
            this,
            { _: DatePicker, year: Int, month: Int, day: Int ->
                Toast.makeText(this, "Date: ${day}/${month + 1}/$year", Toast.LENGTH_SHORT).show()
            },
            calendar.get(Calendar.YEAR),
            calendar.get(Calendar.MONTH),
            calendar.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    private fun showTimePicker() {
        val calendar = Calendar.getInstance()
        TimePickerDialog(
            this,
            { _: TimePicker, hour: Int, minute: Int ->
                Toast.makeText(this, "Time: $hour:$minute", Toast.LENGTH_SHORT).show()
            },
            calendar.get(Calendar.HOUR_OF_DAY),
            calendar.get(Calendar.MINUTE),
            false
        ).show()
    }
}
