package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class PaymentFrequency(val displayName: String) {
    DAILY("Daily"),
    WEEKLY("Weekly"),
    MONTHLY("Monthly"),
    ONE_TIME("One Time")
}

@Entity(tableName = "scheduled_payments")
data class ScheduledPayment(
    @PrimaryKey val id: String,
    val userId: String,
    val recipient: String,
    val recipientUpiId: String,
    val amount: Double,
    val frequency: PaymentFrequency = PaymentFrequency.MONTHLY,
    val nextRun: Long,
    val lastRun: Long? = null,
    val category: ExpenseCategory = ExpenseCategory.BILLS,
    val note: String = "",
    val enabled: Boolean = true,
    val createdTimestamp: Long = System.currentTimeMillis()
)
