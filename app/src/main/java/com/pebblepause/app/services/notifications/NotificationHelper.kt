package com.pebblepause.app.services.notifications

import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.pebblepause.app.R
import com.pebblepause.app.core.permissions.PermissionHelper

object NotificationHelper {
    const val CHANNEL_REMINDERS = "pebble_reminders"

    fun ensureChannels(context: Context) {
        val channel = NotificationChannel(
            CHANNEL_REMINDERS,
            "Intentional Usage Reminders",
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = "Gentle reminders for session duration, daily budgets, and bedtime."
        }
        val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        manager.createNotificationChannel(channel)
    }

    @SuppressLint("MissingPermission")
    fun showGentleReminder(context: Context, id: Int, title: String, message: String) {
        if (!PermissionHelper.hasNotificationPermission(context)) return
        ensureChannels(context)
        val notification = NotificationCompat.Builder(context, CHANNEL_REMINDERS)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setAutoCancel(true)
            .build()
        NotificationManagerCompat.from(context).notify(id, notification)
    }
}
