package com.example.projectmedisafe

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build

class NotificationMenagerCalling(var context: Context, var notification: Notification.Builder) {
    private val notificationManager =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

    fun createChannel(channelId: String = CHANEL_ID, channelName: String = "Notification", importance: Int = NotificationManager.IMPORTANCE_DEFAULT) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationChannel = NotificationChannel(channelId, channelName, importance)
            notificationManager.createNotificationChannel(notificationChannel)
        }
    }

    fun startNotify(notificationId: Int) {
        notificationManager.notify(notificationId, notification.build())
    }
}
