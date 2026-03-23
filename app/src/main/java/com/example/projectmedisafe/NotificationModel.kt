package com.example.projectmedisafe

import android.app.Notification
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build

const val CHANEL_ID = "com.example.projectmedisafe"
const val MED_CHANEL_ID = "com.example.projectmedisafe.medication"
const val EMERGENCY_NOTIFICATION_ID = 1001

class NotificationModel(var context: Context, var title: String, var content: String) {
    private val intent = Intent(context.applicationContext, MainActivity::class.java).apply {
        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
    }
    private val pendingIntent: PendingIntent = PendingIntent.getActivity(
        context,
        0,
        intent,
        PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
    )

    fun createNotification(): Notification.Builder {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, CHANEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }
        
        // Create delete intent ONLY when creating the emergency notification.
        // This prevents medication reminders from accidentally overwriting the 
        // emergency notification's data in the system's PendingIntent registry.
        val deleteIntent: PendingIntent = Intent(context, NotificationReceiver::class.java).let {
            it.putExtra("title", title)
            it.putExtra("content", content)
            it.putExtra("isMedication", false)
            PendingIntent.getBroadcast(
                context,
                EMERGENCY_NOTIFICATION_ID,
                it,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
        }

        return builder.apply {
            setContentTitle(title)
            setContentText(content)
            setSmallIcon(R.drawable.ic_launcher_foreground)
            setContentIntent(pendingIntent)
            setDeleteIntent(deleteIntent)
            setAutoCancel(false)
            setOngoing(true)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                setCategory(Notification.CATEGORY_STATUS)
            }
            setStyle(Notification.BigTextStyle().bigText(content))
        }
    }

    fun createMedicationNotification(): Notification.Builder {
        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            Notification.Builder(context, MED_CHANEL_ID)
        } else {
            @Suppress("DEPRECATION")
            Notification.Builder(context)
        }

        return builder.apply {
            setContentTitle(title)
            setContentText(content)
            setSmallIcon(R.drawable.ic_launcher_foreground)
            setContentIntent(pendingIntent)
            // No delete intent for medication reminders, so they can be swiped away normally.
            setAutoCancel(true)
            setOngoing(false)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                setCategory(Notification.CATEGORY_REMINDER)
            }
            setStyle(Notification.BigTextStyle().bigText(content))
        }
    }
}
