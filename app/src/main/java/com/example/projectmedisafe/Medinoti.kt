package com.example.projectmedisafe

import android.app.AlarmManager
import android.app.PendingIntent
import android.app.TimePickerDialog
import android.content.Context
import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.util.Calendar
import java.util.UUID

class Medinoti : AppCompatActivity() {

    private lateinit var medicationRecyclerView: RecyclerView
    private lateinit var emptyView: View
    private lateinit var adapter: MedicationAdapter
    private var medicationList = mutableListOf<Medication>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_medinoti)
        
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            finish()
        }

        medicationRecyclerView = findViewById(R.id.medicationRecyclerView)
        emptyView = findViewById(R.id.emptyView)
        val addMedicationFab = findViewById<FloatingActionButton>(R.id.addMedicationFab)

        loadMedications()

        adapter = MedicationAdapter(
            medicationList,
            onEditClick = { medication -> showEditMedicationDialog(medication) },
            onDeleteClick = { medication -> showDeleteConfirmation(medication) }
        )
        
        medicationRecyclerView.layoutManager = LinearLayoutManager(this)
        medicationRecyclerView.adapter = adapter

        updateEmptyView()

        addMedicationFab.setOnClickListener {
            showAddMedicationDialog()
        }
    }

    private fun showAddMedicationDialog() {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_medication, null)
        val medNameEditText = dialogView.findViewById<EditText>(R.id.medNameEditText)
        val medStrengthEditText = dialogView.findViewById<EditText>(R.id.medStrengthEditText)
        val medNotesEditText = dialogView.findViewById<EditText>(R.id.medNotesEditText)
        val unitAutoComplete = dialogView.findViewById<AutoCompleteTextView>(R.id.unitAutoComplete)
        val pickTimeButton = dialogView.findViewById<Button>(R.id.pickTimeButton)
        val selectedTimeText = dialogView.findViewById<TextView>(R.id.selectedTimeText)
        
        // Setup units dropdown
        val units = arrayOf("mg", "micrograms", "ml", "grams", "เม็ด", "หยด")
        val unitAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, units)
        unitAutoComplete.setAdapter(unitAdapter)
        unitAutoComplete.setText(units[0], false)

        var selectedHour = -1
        var selectedMinute = -1

        pickTimeButton.setOnClickListener {
            val calendar = Calendar.getInstance()
            val hour = calendar.get(Calendar.HOUR_OF_DAY)
            val minute = calendar.get(Calendar.MINUTE)

            TimePickerDialog(this, { _, h, m ->
                selectedHour = h
                selectedMinute = m
                selectedTimeText.text = String.format("เวลาที่เลือก: %02d:%02d", h, m)
            }, hour, minute, true).show()
        }

        val dialog = AlertDialog.Builder(this)
            .setView(dialogView)
            .setPositiveButton("เพิ่ม") { _, _ ->
                val name = medNameEditText.text.toString()
                if (name.isNotEmpty() && selectedHour != -1) {
                    val timeString = String.format(" %02d:%02d", selectedHour, selectedMinute)
                    val newMed = Medication(
                        id = UUID.randomUUID().toString(),
                        name = name,
                        time = timeString,
                        strength = medStrengthEditText.text.toString(),
                        unit = unitAutoComplete.text.toString(),
                        notes = medNotesEditText.text.toString()
                    )
                    medicationList.add(newMed)
                    saveMedications()
                    
                    scheduleAlarm(newMed, selectedHour, selectedMinute)
                    
                    adapter.updateData(medicationList)
                    updateEmptyView()
                    Toast.makeText(this, "เพิ่มรายการยาแล้ว", Toast.LENGTH_SHORT).show()
                } else {
                    Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("ยกเลิก", null)
            .create()

        dialog.show()

        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("ยืนยันการยกเลิก")
                .setMessage("คุณต้องการยกเลิกการเพิ่มข้อมูลใช่หรือไม่?")
                .setPositiveButton("ใช่") { _, _ ->
                    dialog.dismiss()
                }
                .setNegativeButton("ไม่", null)
                .show()
        }
    }

    private fun showEditMedicationDialog(medication: Medication) {
        val dialogView = LayoutInflater.from(this).inflate(R.layout.dialog_add_medication, null)
        val medNameEditText = dialogView.findViewById<EditText>(R.id.medNameEditText)
        val medStrengthEditText = dialogView.findViewById<EditText>(R.id.medStrengthEditText)
        val medNotesEditText = dialogView.findViewById<EditText>(R.id.medNotesEditText)
        val unitAutoComplete = dialogView.findViewById<AutoCompleteTextView>(R.id.unitAutoComplete)
        val pickTimeButton = dialogView.findViewById<Button>(R.id.pickTimeButton)
        val selectedTimeText = dialogView.findViewById<TextView>(R.id.selectedTimeText)
        
        // Setup units dropdown
        val units = arrayOf("mg", "micrograms", "ml", "grams", "เม็ด", "หยด")
        val unitAdapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, units)
        unitAutoComplete.setAdapter(unitAdapter)

        // Set initial values
        medNameEditText.setText(medication.name)
        medStrengthEditText.setText(medication.strength)
        medNotesEditText.setText(medication.notes)
        unitAutoComplete.setText(medication.unit, false)
        selectedTimeText.text = "เวลาที่เลือก: ${medication.time}"
        
        val timeParts = medication.time?.trim()?.split(":")
        var selectedHour = timeParts?.get(0)?.toInt() ?: 0
        var selectedMinute = timeParts?.get(1)?.toInt() ?: 0

        pickTimeButton.setOnClickListener {
            TimePickerDialog(this, { _, h, m ->
                selectedHour = h
                selectedMinute = m
                selectedTimeText.text = String.format("เวลาที่เลือก: %02d:%02d", h, m)
            }, selectedHour, selectedMinute, true).show()
        }

        val dialog = AlertDialog.Builder(this)
            .setTitle("แก้ไขรายการยา")
            .setView(dialogView)
            .setPositiveButton("บันทึก") { _, _ ->
                val name = medNameEditText.text.toString()
                if (name.isNotEmpty()) {
                    val timeString = String.format(" %02d:%02d", selectedHour, selectedMinute)
                    
                    val index = medicationList.indexOfFirst { it.id == medication.id }
                    if (index != -1) {
                        val updatedMed = Medication(
                            id = medication.id,
                            name = name,
                            time = timeString,
                            strength = medStrengthEditText.text.toString(),
                            unit = unitAutoComplete.text.toString(),
                            notes = medNotesEditText.text.toString()
                        )
                        medicationList[index] = updatedMed
                        
                        cancelAlarm(medication)
                        scheduleAlarm(updatedMed, selectedHour, selectedMinute)
                        
                        saveMedications()
                        adapter.updateData(medicationList)
                        Toast.makeText(this, "แก้ไขรายการยาแล้ว", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("ยกเลิก", null)
            .create()

        dialog.show()
        
        dialog.getButton(AlertDialog.BUTTON_NEGATIVE).setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("ยืนยันการยกเลิก")
                .setMessage("คุณต้องการยกเลิกการแก้ไขข้อมูลใช่หรือไม่?")
                .setPositiveButton("ใช่") { _, _ ->
                    dialog.dismiss()
                }
                .setNegativeButton("ไม่", null)
                .show()
        }
    }

    private fun scheduleAlarm(medication: Medication, hour: Int, minute: Int) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, NotificationReceiver::class.java).apply {
            putExtra("title", "ได้เวลาทานยาแล้ว")
            val info = if (!medication.strength.isNullOrEmpty()) " (${medication.strength} ${medication.unit ?: ""})" else ""
            val notes = if (!medication.notes.isNullOrEmpty()) "\nหมายเหตุ: ${medication.notes}" else ""
            putExtra("content", "กรุณาทานยา: ${medication.name}$info$notes")
            putExtra("isMedication", true)
            putExtra("notificationId", medication.id.hashCode())
        }

        val pendingIntent = PendingIntent.getBroadcast(
            this,
            medication.id.hashCode(),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val calendar = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            if (before(Calendar.getInstance())) {
                add(Calendar.DATE, 1)
            }
        }

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            calendar.timeInMillis,
            pendingIntent
        )
    }

    private fun cancelAlarm(medication: Medication) {
        val alarmManager = getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(this, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            this,
            medication.id?.hashCode() ?: 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
        alarmManager.cancel(pendingIntent)
    }

    private fun showDeleteConfirmation(medication: Medication) {
        AlertDialog.Builder(this)
            .setTitle("ลบรายการยา")
            .setMessage("คุณต้องการลบ ${medication.name} ใช่หรือไม่?")
            .setPositiveButton("ลบ") { _, _ ->
                cancelAlarm(medication)
                medicationList.removeAll { it.id == medication.id }
                saveMedications()
                adapter.updateData(medicationList)
                updateEmptyView()
            }
            .setNegativeButton("ยกเลิก", null)
            .show()
    }

    private fun updateEmptyView() {
        if (medicationList.isEmpty()) {
            emptyView.visibility = View.VISIBLE
            medicationRecyclerView.visibility = View.GONE
        } else {
            emptyView.visibility = View.GONE
            medicationRecyclerView.visibility = View.VISIBLE
        }
    }

    private fun saveMedications() {
        val sharedPreferences = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        val json = Gson().toJson(medicationList)
        sharedPreferences.edit().putString("medication_list", json).apply()
    }

    private fun loadMedications() {
        val sharedPreferences = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        val json = sharedPreferences.getString("medication_list", null)
        if (json != null) {
            val type = object : TypeToken<MutableList<Medication>>() {}.type
            medicationList = Gson().fromJson(json, type)
        }
    }
}
