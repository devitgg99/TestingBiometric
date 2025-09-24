package com.example.testingbiometric.Location

import android.app.Application
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build

// Application class to create notification channel at app startup
class LocationApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                "location",  // must match channel ID used in service
                "Location Tracking",
                NotificationManager.IMPORTANCE_LOW
            )
            val notificationManager =
                getSystemService(NOTIFICATION_SERVICE) as NotificationManager
            notificationManager.createNotificationChannel(channel)
        }
    }
}
