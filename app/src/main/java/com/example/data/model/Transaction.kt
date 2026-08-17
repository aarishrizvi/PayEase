package com.example.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    SENT,
    RECEIVED,
    SCHEDULED,
    SPLIT_SETTLE
}

enum class TransactionStatus {
    SUCCESS,
    FAILED,
    PENDING
}

enum class ExpenseCategory(val displayName: String, val iconName: String) {
    FOOD("Food & Dining", "restaurant"),
    SHOPPING("Shopping", "shopping_bag"),
    BILLS("Bills & Utilities", "receipt_long"),
    TRAVEL("Travel & Transport", "directions_car"),
    ENTERTAINMENT("Entertainment", "movie"),
    EDUCATION("Education", "school"),
    TRANSFER("Direct Transfer", "swap_horiz"),
    RENT("Rent & Housing", "home"),
    OTHER("Other Expenses", "category")
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey val id: String,
    val userId: String,
    val type: TransactionType,
    val amount: Double,
    val counterparty: String,
    val counterpartyUpiId: String,
    val category: ExpenseCategory,
    val note: String = "",
    val status: TransactionStatus = TransactionStatus.SUCCESS,
    val timestamp: Long = System.currentTimeMillis(),
    val transactionReference: String,
    val utrNumber: String = "",
    val paymentMode: String = "UPI"
)
