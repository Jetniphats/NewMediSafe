package com.example.projectmedisafe

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class MainActivity : AppCompatActivity() {

    private var cardView1: CardView? = null
    private var cardView2: CardView? = null
    private var cardView3: CardView? = null

    private var textView2: TextView? = null
    private var textViewDob: TextView? = null
    private var textView: TextView? = null
    private var textViewPhysique: TextView? = null
    private var textView7: TextView? = null
    private var textView8: TextView? = null
    private var textView9: TextView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        
        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        setSupportActionBar(toolbar)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Initialize Views
        cardView1 = findViewById(R.id.CardView1)
        cardView2 = findViewById(R.id.CardView2)
        cardView3 = findViewById(R.id.CardView3)

        textView2 = findViewById(R.id.textView2)
        textViewDob = findViewById(R.id.textViewDob)
        textView = findViewById(R.id.textView)
        textViewPhysique = findViewById(R.id.textViewPhysique)
        textView7 = findViewById(R.id.textView7)
        textView8 = findViewById(R.id.textView8)
        textView9 = findViewById(R.id.textView9)

        cardView3?.setOnClickListener {
            val intent = Intent(this, Medinoti::class.java)
            startActivity(intent)
        }

        cardView2?.setOnClickListener {
            val intent = Intent(this, CallsActivity::class.java)
            startActivity(intent)
        }

        cardView1?.setOnClickListener {
            val intent = Intent(this, MainActivity2::class.java)
            intent.putExtra("หัวข้อ", "ข้อมูลฉุกเฉิน")
            startActivity(intent)
        }

        // Start Fall Detection Service
        val serviceIntent = Intent(this, FallDetectionService::class.java)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            startForegroundService(serviceIntent)
        } else {
            startService(serviceIntent)
        }

        // Load and display saved data
        displaySavedData()
    }

    override fun onCreateOptionsMenu(menu: Menu?): Boolean {
        menuInflater.inflate(R.menu.main_menu, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        if (item.itemId == R.id.action_settings) {
            val intent = Intent(this, SettingsActivity::class.java)
            startActivity(intent)
            return true
        }
        return super.onOptionsItemSelected(item)
    }

    override fun onResume() {
        super.onResume()
        // Refresh displayed data when returning to this activity
        displaySavedData()
    }

    private fun displaySavedData() {
        val sharedPreferences = getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        
        val name = sharedPreferences.getString("name", "ชื่อ-นามสกุล")
        val dob = sharedPreferences.getString("dob", "-")
        val weight = sharedPreferences.getString("weight", "-")
        val height = sharedPreferences.getString("height", "-")
        
        val bloodGroupIndex = sharedPreferences.getInt("bloodGroupIndex", 0)
        val bloodGroups = arrayOf("กรุ๊ปเลือด", "A", "B", "AB", "O")
        val bloodGroup = if (bloodGroupIndex < bloodGroups.size) bloodGroups[bloodGroupIndex] else "กรุ๊ปเลือด"
        
        val disease = sharedPreferences.getString("disease", "โรคประจำตัว")
        val allergy = sharedPreferences.getString("allergy", "อาการแพ้")
        val number = sharedPreferences.getString("number", "เบอร์ติดต่อฉุกเฉิน")

        textView2?.text = if (name.isNullOrEmpty()) "ชื่อ-นามสกุล" else name
        textViewDob?.text = if (dob.isNullOrEmpty() || dob == "-") "-" else dob
        textView?.text = bloodGroup
        
        val wDisplay = if (weight.isNullOrEmpty() || weight == "-") "-" else weight
        val hDisplay = if (height.isNullOrEmpty() || height == "-") "-" else height
        textViewPhysique?.text = "$wDisplay kg / $hDisplay cm"

        textView7?.text = if (disease.isNullOrEmpty()) "โรคประจำตัว" else disease
        textView8?.text = if (allergy.isNullOrEmpty()) "อาการแพ้" else allergy
        textView9?.text = if (number.isNullOrEmpty()) "เบอร์ติดต่อฉุกเฉิน" else number
    }
}
