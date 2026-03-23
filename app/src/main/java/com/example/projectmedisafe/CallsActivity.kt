package com.example.projectmedisafe

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.widget.Button
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.Toolbar
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class CallsActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_calls)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        val toolbar = findViewById<Toolbar>(R.id.toolbar)
        toolbar.setNavigationOnClickListener {
            val intent = Intent(this, MainActivity::class.java)
            intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_SINGLE_TOP
            startActivity(intent)
        }


        findViewById<CardView>(R.id.CardView1).setOnClickListener {
            makeCall("1669")
        }

        findViewById<CardView>(R.id.CardView2).setOnClickListener {
            makeCall("1554")
        }

        findViewById<CardView>(R.id.CardView3).setOnClickListener {
            makeCall("1367")
        }

        findViewById<CardView>(R.id.CardView4).setOnClickListener {
            makeCall("1323")
        }

        findViewById<CardView>(R.id.CardView5).setOnClickListener {
            makeCall("1784")
        }

        findViewById<CardView>(R.id.CardView6).setOnClickListener {
            makeCall("1418")
        }
    }

    private fun makeCall(phoneNumber: String) {
        val intent = Intent(Intent.ACTION_DIAL)
        intent.data = Uri.parse("tel:$phoneNumber")
        startActivity(intent)
    }
}
