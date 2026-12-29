package com.barbar.app.util

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

object BarbarNotificationHelper {
    const val CHANNEL_ORDERS = "barbar_orders"
    const val CHANNEL_REFERRALS = "barbar_referrals"
    const val CHANNEL_REMINDERS = "barbar_reminders"

    fun createChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_ORDERS,
                    "Bookings & Cancellations",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Real-time updates for booking confirmations, cancellations, OTPs, and haircut selfie settlements."
                },
                NotificationChannel(
                    CHANNEL_REFERRALS,
                    "Referrals & BCP Rewards",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Alerts when you earn +100 BCP from referrals or activate memberships."
                },
                NotificationChannel(
                    CHANNEL_REMINDERS,
                    "Appointment Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ).apply {
                    description = "Upcoming salon and at-home appointment reminders."
                }
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }

    fun showNotification(
        context: Context,
        channelId: String,
        title: String,
        body: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return
        }

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(context)
            .notify((System.currentTimeMillis() % Int.MAX_VALUE).toInt(), notification)
    }
}
