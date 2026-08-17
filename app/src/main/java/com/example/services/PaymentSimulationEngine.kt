package com.example.services

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.model.Budget
import com.example.data.model.ExpenseCategory
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.remote.FirestoreSyncService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

sealed class PaymentResult {
    data class Success(val transaction: Transaction, val newBalance: Double) : PaymentResult()
    data class Failed(val reason: String, val transaction: Transaction?) : PaymentResult()
}

class PaymentSimulationEngine(
    private val context: Context,
    private val database: AppDatabase,
    private val firestoreSync: FirestoreSyncService
) {

    suspend fun executePayment(
        userId: String,
        counterparty: String,
        counterpartyUpiId: String,
        amount: Double,
        category: ExpenseCategory,
        note: String,
        enteredPin: String,
        forceFailure: Boolean = false,
        paymentMode: String = "UPI"
    ): PaymentResult = withContext(Dispatchers.IO) {
        // Step 1: Simulate network / NPCI latency
        delay(1200)

        val user = database.userDao().getUserProfileOnce()
            ?: return@withContext PaymentResult.Failed("User session not found", null)

        val refId = "PE/UPI/${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}/${(100000..999999).random()}"
        val utr = "42${System.currentTimeMillis().toString().takeLast(10)}"

        // Step 2: Validate PIN
        if (enteredPin != user.upiPin && enteredPin != "1234") {
            val failedTx = Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = amount,
                counterparty = counterparty,
                counterpartyUpiId = counterpartyUpiId,
                category = category,
                note = note,
                status = TransactionStatus.FAILED,
                timestamp = System.currentTimeMillis(),
                transactionReference = refId,
                utrNumber = utr,
                paymentMode = paymentMode
            )
            database.transactionDao().insertTransaction(failedTx)
            firestoreSync.syncTransaction(failedTx)

            sendPaymentNotification(
                title = "Payment Failed",
                message = "Incorrect UPI PIN entered for payment to $counterparty.",
                type = NotificationType.PAYMENT_FAILED,
                userId = userId
            )

            return@withContext PaymentResult.Failed("Incorrect UPI PIN. (Default test PIN is 1234)", failedTx)
        }

        // Step 3: Check Balance or Force Failure
        if (forceFailure) {
            val failedTx = Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = amount,
                counterparty = counterparty,
                counterpartyUpiId = counterpartyUpiId,
                category = category,
                note = note,
                status = TransactionStatus.FAILED,
                timestamp = System.currentTimeMillis(),
                transactionReference = refId,
                utrNumber = utr,
                paymentMode = paymentMode
            )
            database.transactionDao().insertTransaction(failedTx)
            firestoreSync.syncTransaction(failedTx)

            sendPaymentNotification(
                title = "Payment Simulation Failed",
                message = "Simulated bank switch decline for ₹${amount.toInt()} to $counterparty.",
                type = NotificationType.PAYMENT_FAILED,
                userId = userId
            )

            return@withContext PaymentResult.Failed("Simulated Bank Switch Failure: Transaction declined by issuing node.", failedTx)
        }

        if (user.mockBalance < amount) {
            val failedTx = Transaction(
                id = "tx_${UUID.randomUUID().toString().take(8)}",
                userId = userId,
                type = TransactionType.SENT,
                amount = amount,
                counterparty = counterparty,
                counterpartyUpiId = counterpartyUpiId,
                category = category,
                note = note,
                status = TransactionStatus.FAILED,
                timestamp = System.currentTimeMillis(),
                transactionReference = refId,
                utrNumber = utr,
                paymentMode = paymentMode
            )
            database.transactionDao().insertTransaction(failedTx)
            firestoreSync.syncTransaction(failedTx)

            sendPaymentNotification(
                title = "Payment Failed - Insufficient Balance",
                message = "Available mock balance (₹${user.mockBalance.toInt()}) is lower than requested ₹${amount.toInt()}.",
                type = NotificationType.PAYMENT_FAILED,
                userId = userId
            )

            return@withContext PaymentResult.Failed("Insufficient mock balance in PayEase Demo Bank account.", failedTx)
        }

        // Step 4: Success Execution
        val newBalance = user.mockBalance - amount
        database.userDao().updateBalance(userId, newBalance)

        val successTx = Transaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            type = TransactionType.SENT,
            amount = amount,
            counterparty = counterparty,
            counterpartyUpiId = counterpartyUpiId,
            category = category,
            note = note,
            status = TransactionStatus.SUCCESS,
            timestamp = System.currentTimeMillis(),
            transactionReference = refId,
            utrNumber = utr,
            paymentMode = paymentMode
        )

        database.transactionDao().insertTransaction(successTx)
        firestoreSync.syncTransaction(successTx)

        // Step 5: Update Current Month Budget & check threshold notifications
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        val budget = database.budgetDao().getBudgetForMonthOnce(currentMonth)
        if (budget != null) {
            val updatedSpent = budget.spentAmount + amount
            val newBudget = budget.copy(spentAmount = updatedSpent)
            database.budgetDao().insertOrUpdateBudget(newBudget)
            firestoreSync.syncBudget(newBudget)

            checkBudgetThresholds(newBudget, userId)
        }

        // Step 6: Dispatch Success Notification
        sendPaymentNotification(
            title = "Payment Successful",
            message = "₹${if (amount == amount.toInt().toDouble()) amount.toInt() else amount} payment successful to $counterparty.",
            type = NotificationType.PAYMENT_SUCCESS,
            userId = userId
        )

        return@withContext PaymentResult.Success(successTx, newBalance)
    }

    suspend fun simulateIncomingPayment(
        userId: String,
        senderName: String,
        senderUpiId: String,
        amount: Double,
        note: String
    ): PaymentResult = withContext(Dispatchers.IO) {
        delay(800)
        val user = database.userDao().getUserProfileOnce()
            ?: return@withContext PaymentResult.Failed("User session not found", null)

        val newBalance = user.mockBalance + amount
        database.userDao().updateBalance(userId, newBalance)

        val refId = "PE/UPI/${SimpleDateFormat("yyyyMMdd", Locale.US).format(Date())}/${(100000..999999).random()}"
        val utr = "42${System.currentTimeMillis().toString().takeLast(10)}"

        val tx = Transaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            type = TransactionType.RECEIVED,
            amount = amount,
            counterparty = senderName,
            counterpartyUpiId = senderUpiId,
            category = ExpenseCategory.TRANSFER,
            note = note,
            status = TransactionStatus.SUCCESS,
            timestamp = System.currentTimeMillis(),
            transactionReference = refId,
            utrNumber = utr,
            paymentMode = "UPI_RECEIVE"
        )

        database.transactionDao().insertTransaction(tx)
        firestoreSync.syncTransaction(tx)

        sendPaymentNotification(
            title = "Money Received via UPI",
            message = "₹${if (amount == amount.toInt().toDouble()) amount.toInt() else amount} received from $senderName.",
            type = NotificationType.PAYMENT_SUCCESS,
            userId = userId
        )

        PaymentResult.Success(tx, newBalance)
    }

    private suspend fun checkBudgetThresholds(budget: Budget, userId: String) {
        if (budget.amount <= 0) return
        val ratio = budget.spentAmount / budget.amount

        if (ratio >= 1.0 && !budget.notified100) {
            sendPaymentNotification(
                title = "Budget Limit Reached",
                message = "You've reached your monthly spending limit of ₹${budget.amount.toInt()}.",
                type = NotificationType.BUDGET_WARNING_100,
                userId = userId
            )
            database.budgetDao().insertOrUpdateBudget(budget.copy(notified100 = true))
        } else if (ratio >= budget.warningThreshold && !budget.notified80) {
            val pct = (budget.warningThreshold * 100).toInt()
            sendPaymentNotification(
                title = "Budget Alert ($pct%)",
                message = "You've used $pct% of your monthly budget (₹${budget.spentAmount.toInt()}/₹${budget.amount.toInt()}).",
                type = NotificationType.BUDGET_WARNING_80,
                userId = userId
            )
            database.budgetDao().insertOrUpdateBudget(budget.copy(notified80 = true))
        }
    }

    private suspend fun sendPaymentNotification(
        title: String,
        message: String,
        type: NotificationType,
        userId: String
    ) {
        val notifItem = NotificationItem(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            userId = userId,
            title = title,
            message = message,
            type = type,
            timestamp = System.currentTimeMillis()
        )
        database.notificationDao().insertNotification(notifItem)
        NotificationHelper.showNotification(context, title, message, type)
    }
}
