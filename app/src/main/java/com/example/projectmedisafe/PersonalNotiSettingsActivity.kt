package com.example.projectmedisafe

import android.content.Context
import android.os.Bundle
import android.view.View
import android.widget.CheckBox
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.core.content.edit
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton

class PersonalNotiSettingsActivity : AppCompatActivity() {

    private lateinit var cbName: CheckBox
    private lateinit var cbDob: CheckBox
    private lateinit var cbBlood: CheckBox
    private lateinit var cbPhysique: CheckBox
    private lateinit var cbDisease: CheckBox
    private lateinit var cbAllergy: CheckBox
    private lateinit var cbNumber: CheckBox
    private lateinit var cbInsurance: CheckBox

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_personal_noti_settings)

        val mainView = findViewById<View>(R.id.toolbar)
        ViewCompat.setOnApplyWindowInsetsListener(mainView) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener { finish() }

        // Initialize CheckBoxes
        cbName = findViewById(R.id.cbName)
        cbDob = findViewById(R.id.cbDob)
        cbBlood = findViewById(R.id.cbBlood)
        cbPhysique = findViewById(R.id.cbPhysique)
        cbDisease = findViewById(R.id.cbDisease)
        cbAllergy = findViewById(R.id.cbAllergy)
        cbNumber = findViewById(R.id.cbNumber)
        cbInsurance = findViewById(R.id.cbInsurance)

        loadSettings()

        findViewById<MaterialButton>(R.id.btnSaveSettings).setOnClickListener {
            saveSettings()
            Toast.makeText(this, "บันทึกการตั้งค่าแล้ว", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    private fun loadSettings() {
        val prefs = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        cbName.isChecked = prefs.getBoolean("noti_show_name", true)
        cbDob.isChecked = prefs.getBoolean("noti_show_dob", true)
        cbBlood.isChecked = prefs.getBoolean("noti_show_blood", true)
        cbPhysique.isChecked = prefs.getBoolean("noti_show_physique", true)
        cbDisease.isChecked = prefs.getBoolean("noti_show_disease", true)
        cbAllergy.isChecked = prefs.getBoolean("noti_show_allergy", true)
        cbNumber.isChecked = prefs.getBoolean("noti_show_number", true)
        cbInsurance.isChecked = prefs.getBoolean("noti_show_insurance", true)
    }

    private fun saveSettings() {
        getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE).edit {
            putBoolean("noti_show_name", cbName.isChecked)
            putBoolean("noti_show_dob", cbDob.isChecked)
            putBoolean("noti_show_blood", cbBlood.isChecked)
            putBoolean("noti_show_physique", cbPhysique.isChecked)
            putBoolean("noti_show_disease", cbDisease.isChecked)
            putBoolean("noti_show_allergy", cbAllergy.isChecked)
            putBoolean("noti_show_number", cbNumber.isChecked)
            putBoolean("noti_show_insurance", cbInsurance.isChecked)
        }
    }
}
