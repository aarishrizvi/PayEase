package com.example.services

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.example.MainActivity
import com.example.data.model.NotificationType
import java.util.concurrent.atomic.AtomicInteger

object NotificationHelper {

    const val CHANNEL_PAYMENTS = "payease_payments_channel"
    const val CHANNEL_BUDGETS = "payease_budgets_channel"
    const val CHANNEL_REMINDERS = "payease_reminders_channel"
    const val CHANNEL_SCHEDULED = "payease_scheduled_channel"

    private val notificationCounter = AtomicInteger(1000)

    fun createNotificationChannels(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager

            val paymentChannel = NotificationChannel(
                CHANNEL_PAYMENTS,
                "PayEase Payments & UPI Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Real-time alerts for payment success, incoming UPI funds, and failures"
                enableVibration(true)
            }

            val budgetChannel = NotificationChannel(
                CHANNEL_BUDGETS,
                "PayEase Smart Budget Alerts",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Proactive threshold warnings at 80% and 100% spending caps"
                enableVibration(true)
            }

            val reminderChannel = NotificationChannel(
                CHANNEL_REMINDERS,
                "PayEase Split Bill Reminders",
                NotificationManager.IMPORTANCE_DEFAULT
            ).apply {
                description = "Reminders for pending split group shares"
            }

            val scheduledChannel = NotificationChannel(
                CHANNEL_SCHEDULED,
                "PayEase Scheduled Recurring Debits",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Execution logs and upcoming recurring UPI alerts"
            }

            notificationManager.createNotificationChannels(
                listOf(paymentChannel, budgetChannel, reminderChannel, scheduledChannel)
            )
        }
    }

    fun showNotification(
        context: Context,
        title: String,
        message: String,
        type: NotificationType
    ) {
        val channelId = when (type) {
            NotificationType.PAYMENT_SUCCESS, NotificationType.PAYMENT_FAILED -> CHANNEL_PAYMENTS
            NotificationType.BUDGET_WARNING_80, NotificationType.BUDGET_WARNING_100, NotificationType.BUDGET_EXCEEDED -> CHANNEL_BUDGETS
            NotificationType.SPLIT_BILL_REMINDER -> CHANNEL_REMINDERS
            NotificationType.SCHEDULED_PAYMENT -> CHANNEL_SCHEDULED
            NotificationType.SYSTEM_ALERT -> CHANNEL_PAYMENTS
        }

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            0,
            intent,
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT
        )

        val notification = NotificationCompat.Builder(context, channelId)
            .setSmallIcon(android.R.drawable.stat_notify_more)
            .setContentTitle(title)
            .setContentText(message)
            .setStyle(NotificationCompat.BigTextStyle().bigText(message))
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) != PackageManager.PERMISSION_GRANTED
            ) {
                // Permission not yet granted, the in-app notification center will still store it
                return
            }
        }

        runCatching {
            NotificationManagerCompat.from(context).notify(notificationCounter.incrementAndGet(), notification)
        }
    }
}
