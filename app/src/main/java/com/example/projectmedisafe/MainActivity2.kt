package com.example.projectmedisafe

import android.Manifest
import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.ContextCompat
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.textfield.TextInputLayout
import java.util.Calendar

class MainActivity2 : AppCompatActivity() {
    private var textTitle: TextView? = null
    private lateinit var contentEditText: EditText
    private lateinit var dobEditText: EditText
    private lateinit var weightEditText: EditText
    private lateinit var heightEditText: EditText
    private lateinit var selectSpinner: Spinner
    private lateinit var diseaseEditText: EditText
    private lateinit var allergicEditText: EditText
    private lateinit var numberEditText: EditText
    private lateinit var insuranceEditText: EditText

    private lateinit var nameInputLayout: TextInputLayout
    private lateinit var diseaseInputLayout: TextInputLayout
    private lateinit var allergicInputLayout: TextInputLayout
    private lateinit var numberInputLayout: TextInputLayout
    private lateinit var insuranceInputLayout: TextInputLayout

    private val EMERGENCY_NOTIFICATION_ID = 1001

    // Permission request launcher
    private val requestPermissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted: Boolean ->
        if (isGranted) {
            sendNotification()
        } else {
            Toast.makeText(this, "โปรดอนุญาตการแจ้งเตือนเพื่อใช้งานฟีเจอร์นี้", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main2)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Views
        textTitle = findViewById(R.id.textTitle)
        contentEditText = findViewById(R.id.content_editText)
        dobEditText = findViewById(R.id.dob_editText)
        weightEditText = findViewById(R.id.weight_editText)
        heightEditText = findViewById(R.id.height_editText)
        selectSpinner = findViewById(R.id.select_spinner)
        diseaseEditText = findViewById(R.id.disease_editText)
        allergicEditText = findViewById(R.id.allergic_editText)
        numberEditText = findViewById(R.id.number_editText)
        insuranceEditText = findViewById(R.id.insurance_editText)

        nameInputLayout = findViewById(R.id.nameInputLayout)
        diseaseInputLayout = findViewById(R.id.diseaseInputLayout)
        allergicInputLayout = findViewById(R.id.allergicInputLayout)
        numberInputLayout = findViewById(R.id.numberInputLayout)
        insuranceInputLayout = findViewById(R.id.insuranceInputLayout)

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            if (validateInputs()) {
                saveData()
                val intent = Intent(this, MainActivity::class.java)
                intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
            }
        }

        // Setup Date Picker for DOB
        dobEditText.setOnClickListener {
            showDatePicker()
        }

        // Set Title from Intent
        val intentHeader = intent.getStringExtra("หัวข้อ") ?: "ข้อมูลส่วนตัว"
        textTitle?.text = intentHeader

        // Setup Spinner
        val activitiesList = arrayListOf("กรุ๊ปเลือด", "A", "B", "AB", "O")
        ArrayAdapter(this, android.R.layout.simple_spinner_item, activitiesList).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            selectSpinner.adapter = adapter
        }

        // Load saved data
        loadData()

        // Save Button
        findViewById<Button>(R.id.save_editbutton).setOnClickListener {
            if (validateInputs()) {
                openAlertDialog()
            } else {
                Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
            }
        }

        // Notify Button
        findViewById<Button>(R.id.notify_button).setOnClickListener {
            if (validateInputs()) {
                checkNotificationPermissionAndSend()
            } else {
                Toast.makeText(this, "กรุณากรอกข้อมูลให้ครบถ้วน", Toast.LENGTH_SHORT).show()
            }
        }

        // Notification Settings Button
        findViewById<Button>(R.id.noti_settings_button).setOnClickListener {
            val intent = Intent(this, PersonalNotiSettingsActivity::class.java)
            startActivity(intent)
        }
    }

    private fun showDatePicker() {
        val calendar = Calendar.getInstance()
        val year = calendar.get(Calendar.YEAR)
        val month = calendar.get(Calendar.MONTH)
        val day = calendar.get(Calendar.DAY_OF_MONTH)

        DatePickerDialog(this, { _, selectedYear, selectedMonth, selectedDay ->
            val date = "${selectedDay}/${selectedMonth + 1}/${selectedYear}"
            dobEditText.setText(date)
        }, year, month, day).show()
    }

    private fun validateInputs(): Boolean {
        var isValid = true

        if (contentEditText.text.toString().trim().isEmpty()) {
            nameInputLayout.error = "กรุณากรอกชื่อ-นามสกุล"
            isValid = false
        } else {
            nameInputLayout.error = null
        }

        if (diseaseEditText.text.toString().trim().isEmpty()) {
            diseaseInputLayout.error = "กรุณากรอกโรคประจำตัว"
            isValid = false
        } else {
            diseaseInputLayout.error = null
        }

        if (allergicEditText.text.toString().trim().isEmpty()) {
            allergicInputLayout.error = "กรุณากรอกอาการแพ้"
            isValid = false
        } else {
            allergicInputLayout.error = null
        }

        if (numberEditText.text.toString().trim().isEmpty()) {
            numberInputLayout.error = "กรุณากรอกเบอร์ติดต่อฉุกเฉิน"
            isValid = false
        } else {
            numberInputLayout.error = null
        }

        // Optional: Validate Spinner
        if (selectSpinner.selectedItemPosition == 0) {
            isValid = false
            Toast.makeText(this, "กรุณาเลือกกรุ๊ปเลือด", Toast.LENGTH_SHORT).show()
        }

        return isValid
    }

    private fun checkNotificationPermissionAndSend() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            when {
                ContextCompat.checkSelfPermission(
                    this,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED -> {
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
        saveData()
        
        val prefs = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        val title = textTitle?.text.toString()
        
        val contentBuilder = StringBuilder()
        
        if (prefs.getBoolean("noti_show_name", true)) contentBuilder.append("ชื่อ: ${contentEditText.text}\n")
        if (prefs.getBoolean("noti_show_dob", true)) contentBuilder.append("วันเกิด: ${dobEditText.text}\n")
        if (prefs.getBoolean("noti_show_blood", true)) contentBuilder.append("กรุ๊ปเลือด: ${selectSpinner.selectedItem}\n")
        if (prefs.getBoolean("noti_show_physique", true)) contentBuilder.append("สัดส่วน: ${weightEditText.text} kg / ${heightEditText.text} cm\n")
        if (prefs.getBoolean("noti_show_disease", true)) contentBuilder.append("โรคประจำตัว: ${diseaseEditText.text}\n")
        if (prefs.getBoolean("noti_show_allergy", true)) contentBuilder.append("อาการแพ้: ${allergicEditText.text}\n")
        if (prefs.getBoolean("noti_show_number", true)) contentBuilder.append("เบอร์ติดต่อฉุกเฉิน: ${numberEditText.text}\n")
        if (prefs.getBoolean("noti_show_insurance", true)) contentBuilder.append("สิทธิการรักษา: ${insuranceEditText.text}")

        val content = contentBuilder.toString().trim()

        val builder = NotificationModel(this, title, content).createNotification()
        val notificationMenagerCalling = NotificationMenagerCalling(this, builder)

        notificationMenagerCalling.createChannel()
        notificationMenagerCalling.startNotify(EMERGENCY_NOTIFICATION_ID)
    }

    private fun openAlertDialog() {
        AlertDialog.Builder(this).apply {
            setTitle("บันทึกข้อมูล")
            setMessage("คุณต้องการบันทึกข้อมูลหรือไม่?")
            setPositiveButton("บันทึก") { _, _ ->
                saveData()
                Toast.makeText(this@MainActivity2, "บันทึกข้อมูลแล้ว", Toast.LENGTH_SHORT).show()
            }
            setNegativeButton("ยกเลิก") { dialog, _ ->
                dialog.cancel()
            }
            show()
        }
    }

    private fun saveData() {
        val sharedPreferences = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        sharedPreferences.edit {
            putString("name", contentEditText.text.toString())
            putString("dob", dobEditText.text.toString())
            putString("weight", weightEditText.text.toString())
            putString("height", heightEditText.text.toString())
            putInt("bloodGroupIndex", selectSpinner.selectedItemPosition)
            putString("disease", diseaseEditText.text.toString())
            putString("allergy", allergicEditText.text.toString())
            putString("number", numberEditText.text.toString())
            putString("insurance", insuranceEditText.text.toString())
        }
    }

    private fun loadData() {
        val sharedPreferences = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        contentEditText.setText(sharedPreferences.getString("name", ""))
        dobEditText.setText(sharedPreferences.getString("dob", ""))
        weightEditText.setText(sharedPreferences.getString("weight", ""))
        heightEditText.setText(sharedPreferences.getString("height", ""))
        selectSpinner.setSelection(sharedPreferences.getInt("bloodGroupIndex", 0))
        diseaseEditText.setText(sharedPreferences.getString("disease", ""))
        allergicEditText.setText(sharedPreferences.getString("allergy", ""))
        numberEditText.setText(sharedPreferences.getString("number", ""))
        insuranceEditText.setText(sharedPreferences.getString("insurance", ""))
    }
}
