package com.example.projectmedisafe

import android.content.Context
import android.media.AudioAttributes
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class FallAlertActivity : AppCompatActivity() {

    private var ringtone: Ringtone? = null
    private val handler = Handler(Looper.getMainLooper())
    private var isDismissed = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_fall_alert)

        val alertMessage: TextView = findViewById(R.id.alertMessage)
        val dismissButton: Button = findViewById(R.id.dismissButton)

        // Load all user info from SharedPreferences
        val sharedPreferences = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        
        val name = sharedPreferences.getString("name", "-")
        val bloodGroupIndex = sharedPreferences.getInt("bloodGroupIndex", 0)
        val bloodGroups = arrayOf("กรุ๊ปเลือด", "A", "B", "AB", "O")
        val bloodGroup = if (bloodGroupIndex < bloodGroups.size) bloodGroups[bloodGroupIndex] else "-"
        val disease = sharedPreferences.getString("disease", "-")
        val allergy = sharedPreferences.getString("allergy", "-")
        val number = sharedPreferences.getString("number", "-")

        val emergencyInfo = """
            Detect severe impact!
            
            ชื่อ: $name
            กรุ๊ปเลือด: $bloodGroup
            โรคประจำตัว: $disease
            อาการแพ้: $allergy
            เบอร์ติดต่อฉุกเฉิน: $number
        """.trimIndent()

        alertMessage.text = emergencyInfo

        // Prepare the alert sound
        val notificationUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
        ringtone = RingtoneManager.getRingtone(applicationContext, notificationUri)
        
        // Loop the ringtone if supported (Android 9+)
        if (android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.P) {
            ringtone?.isLooping = true
        }

        // Delay the alert sound by 10 seconds
        handler.postDelayed({
            if (!isDismissed) {
                ringtone?.play()
            }
        }, 10000)

        dismissButton.setOnClickListener {
            isDismissed = true
            handler.removeCallbacksAndMessages(null)
            ringtone?.stop()
            finish()
        }
    }

    override fun onPause() {
        super.onPause()
        // Optional: comment out if you want sound to continue when app is minimized
        // ringtone?.stop()
    }

    override fun onDestroy() {
        super.onDestroy()
        isDismissed = true
        handler.removeCallbacksAndMessages(null)
        ringtone?.stop()
    }
}
