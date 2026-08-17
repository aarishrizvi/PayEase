package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class NotificationType {
    PAYMENT_SUCCESS,
    PAYMENT_FAILED,
    SCHEDULED_PAYMENT,
    BUDGET_WARNING_80,
    BUDGET_WARNING_100,
    BUDGET_EXCEEDED,
    SPLIT_BILL_REMINDER,
    SYSTEM_ALERT
}

@Entity(tableName = "notifications")
data class NotificationItem(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String,
    val message: String,
    val type: NotificationType,
    val timestamp: Long = System.currentTimeMillis(),
    val isRead: Boolean = false,
    val referenceId: String? = null
)
