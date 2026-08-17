package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "budgets")
data class Budget(
    @PrimaryKey val id: String,
    val userId: String,
    val month: String, // e.g. "2026-08"
    val amount: Double = 30000.0,
    val warningThreshold: Double = 0.80, // 80% threshold
    val spentAmount: Double = 0.0,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val notified80: Boolean = false,
    val notified100: Boolean = false
) {
    val remainingAmount: Double get() = (amount - spentAmount).coerceAtLeast(0.0)
    val percentageUsed: Float get() = if (amount > 0) ((spentAmount / amount) * 100f).toFloat() else 0f
    val isOverBudget: Boolean get() = spentAmount >= amount
    val isNearBudget: Boolean get() = spentAmount >= (amount * warningThreshold)
}
