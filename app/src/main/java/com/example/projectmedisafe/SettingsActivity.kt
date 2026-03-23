package com.example.projectmedisafe

import android.app.DatePickerDialog
import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.materialswitch.MaterialSwitch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

class SettingsActivity : AppCompatActivity() {

    private lateinit var notificationSwitch: MaterialSwitch
    private lateinit var statusText: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        val mainView = findViewById<View>(R.id.toolbar).parent as View
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        notificationSwitch = findViewById(R.id.notificationSwitch)
        statusText = findViewById(R.id.notificationStatusText)

        val prefs = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        val disabledUntil = prefs.getLong("notifications_disabled_until", 0)
        val currentTime = System.currentTimeMillis()

        if (disabledUntil > currentTime) {
            notificationSwitch.isChecked = false
            updateStatusText(disabledUntil)
        } else {
            notificationSwitch.isChecked = true
            statusText.text = "เปิดใช้งานอยู่"
        }

        notificationSwitch.setOnCheckedChangeListener { _, isChecked ->
            if (isChecked) {
                prefs.edit { remove("notifications_disabled_until") }
                statusText.text = "เปิดใช้งานอยู่"
            } else {
                showDisableOptionsDialog()
            }
        }
    }

    private fun showDisableOptionsDialog() {
        val options = arrayOf("1 ชั่วโมง", "3 ชั่วโมง", "5 ชั่วโมง", "1 วัน", "1 สัปดาห์", "เลือกวันที่เอง")
        AlertDialog.Builder(this)
            .setTitle("ปิดการแจ้งเตือนนานเท่าไร?")
            .setItems(options) { _, which ->
                val calendar = Calendar.getInstance()
                when (which) {
                    0 -> calendar.add(Calendar.HOUR, 1)
                    1 -> calendar.add(Calendar.HOUR, 3)
                    2 -> calendar.add(Calendar.HOUR, 5)
                    3 -> calendar.add(Calendar.DAY_OF_YEAR, 1)
                    4 -> calendar.add(Calendar.WEEK_OF_YEAR, 1)
                    5 -> {
                        showDatePicker()
                        return@setItems
                    }
                }
                saveDisabledUntil(calendar.timeInMillis)
            }
            .setCancelable(false)
            .setNegativeButton("ยกเลิก") { _, _ ->
                notificationSwitch.isChecked = true
            }
            .show()
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        DatePickerDialog(this, { _, year, month, dayOfMonth ->
            val selectedDate = Calendar.getInstance()
            selectedDate.set(year, month, dayOfMonth, 23, 59, 59)
            saveDisabledUntil(selectedDate.timeInMillis)
        }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH)).apply {
            datePicker.minDate = System.currentTimeMillis()
            setOnCancelListener { notificationSwitch.isChecked = true }
            show()
        }
    }

    private fun saveDisabledUntil(timestamp: Long) {
        getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE).edit {
            putLong("notifications_disabled_until", timestamp)
        }
        updateStatusText(timestamp)
    }

    private fun updateStatusText(timestamp: Long) {
        val sdf = SimpleDateFormat("dd MMM yyyy HH:mm", Locale("th", "TH"))
        statusText.text = "ปิดการใช้งานจนถึง: ${sdf.format(Date(timestamp))}"
    }
}
