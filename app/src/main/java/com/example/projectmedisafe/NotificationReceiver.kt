package com.example.projectmedisafe

import android.app.NotificationManager
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent

class NotificationReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        // Check if notifications are globally disabled
        val prefs = context.getSharedPreferences("MedisafePrefs", Context.MODE_PRIVATE)
        val disabledUntil = prefs.getLong("notifications_disabled_until", 0)
        if (System.currentTimeMillis() < disabledUntil) {
            return // Stop and don't show any notification
        }

        val title = intent.getStringExtra("title") ?: "ข้อมูลฉุกเฉิน"
        val content = intent.getStringExtra("content") ?: ""
        val isMedication = intent.getBooleanExtra("isMedication", false)
        val notificationId = intent.getIntExtra("notificationId", 0)

        val notificationModel = NotificationModel(context, title, content)
        
        if (isMedication) {
            val builder = notificationModel.createMedicationNotification()
            val notificationManagerCalling = NotificationMenagerCalling(context, builder)
            notificationManagerCalling.createChannel(
                channelId = MED_CHANEL_ID,
                channelName = "Medication Reminders",
                importance = NotificationManager.IMPORTANCE_HIGH
            )
            notificationManagerCalling.startNotify(notificationId)
        } else {
            val builder = notificationModel.createNotification()
            val notificationManagerCalling = NotificationMenagerCalling(context, builder)
            notificationManagerCalling.createChannel(
                channelId = CHANEL_ID,
                channelName = "Emergency Personal Information Reminder",
                importance = NotificationManager.IMPORTANCE_DEFAULT
            )
            notificationManagerCalling.startNotify(EMERGENCY_NOTIFICATION_ID)
        }
    }
}
