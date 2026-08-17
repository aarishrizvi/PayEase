package com.example.data.repository

import android.content.Context
import com.example.data.local.AppDatabase
import com.example.data.model.AiSpendingInsight
import com.example.data.model.Budget
import com.example.data.model.ExpenseCategory
import com.example.data.model.GroupMember
import com.example.data.model.MemberPaymentStatus
import com.example.data.model.NotificationItem
import com.example.data.model.NotificationType
import com.example.data.model.PaymentFrequency
import com.example.data.model.ScheduledPayment
import com.example.data.model.SplitGroup
import com.example.data.model.SplitStatus
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.UserProfile
import com.example.data.remote.FirestoreSyncService
import com.example.data.remote.GeminiAiService
import com.example.services.NotificationHelper
import com.example.services.PaymentResult
import com.example.services.PaymentSimulationEngine
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PayEaseRepository(
    private val context: Context,
    private val database: AppDatabase,
    private val firestoreSync: FirestoreSyncService,
    private val geminiService: GeminiAiService,
    val paymentEngine: PaymentSimulationEngine
) {

    val userProfileFlow: Flow<UserProfile?> = database.userDao().getUserProfile()
    val allTransactionsFlow: Flow<List<Transaction>> = database.transactionDao().getAllTransactions()
    val allBudgetsFlow: Flow<List<Budget>> = database.budgetDao().getAllBudgets()
    val allSplitGroupsFlow: Flow<List<SplitGroup>> = database.splitDao().getAllGroups()
    val allGroupMembersFlow: Flow<List<GroupMember>> = database.splitDao().getAllMembers()
    val allScheduledPaymentsFlow: Flow<List<ScheduledPayment>> = database.scheduledPaymentDao().getAllScheduledPayments()
    val allNotificationsFlow: Flow<List<NotificationItem>> = database.notificationDao().getAllNotifications()
    val unreadNotificationCountFlow: Flow<Int> = database.notificationDao().getUnreadCount()

    suspend fun initializeOrLoadSession() = withContext(Dispatchers.IO) {
        val existingUser = database.userDao().getUserProfileOnce()
        if (existingUser == null) {
            // First time load: populate demo state for instant seamless academic testing
            loadDemoData()
        }
    }

    suspend fun saveUserProfile(profile: UserProfile) = withContext(Dispatchers.IO) {
        database.userDao().insertOrUpdateUser(profile)
        firestoreSync.syncUserProfile(profile)
    }

    suspend fun updateMockBalance(userId: String, newBalance: Double) = withContext(Dispatchers.IO) {
        database.userDao().updateBalance(userId, newBalance)
    }

    suspend fun addTestFunds(amount: Double) = withContext(Dispatchers.IO) {
        val user = database.userDao().getUserProfileOnce() ?: return@withContext
        val newBal = user.mockBalance + amount
        database.userDao().updateBalance(user.id, newBal)

        val tx = Transaction(
            id = "tx_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            type = com.example.data.model.TransactionType.RECEIVED,
            amount = amount,
            counterparty = "Demo Bank Sandbox",
            counterpartyUpiId = "sandbox@payeasebank",
            category = ExpenseCategory.TRANSFER,
            note = "Academic Test Funds Deposit",
            status = TransactionStatus.SUCCESS,
            timestamp = System.currentTimeMillis(),
            transactionReference = "PE/DEP/${(100000..999999).random()}",
            utrNumber = "42${System.currentTimeMillis().toString().takeLast(10)}",
            paymentMode = "MOCK_DEPOSIT"
        )
        database.transactionDao().insertTransaction(tx)

        val notif = NotificationItem(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            userId = user.id,
            title = "Test Funds Added",
            message = "₹${amount.toInt()} added to your PayEase Demo Bank balance.",
            type = NotificationType.SYSTEM_ALERT
        )
        database.notificationDao().insertNotification(notif)
    }

    suspend fun updateBudget(budget: Budget) = withContext(Dispatchers.IO) {
        database.budgetDao().insertOrUpdateBudget(budget)
        firestoreSync.syncBudget(budget)
    }

    fun getBudgetForCurrentMonth(): Flow<Budget?> {
        val month = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        return database.budgetDao().getBudgetForMonth(month)
    }

    suspend fun createSplitGroup(
        name: String,
        totalAmount: Double,
        note: String,
        participants: List<String>
    ): String = withContext(Dispatchers.IO) {
        val user = database.userDao().getUserProfileOnce() ?: DemoDataProvider.getDemoUserProfile()
        val groupId = "split_${UUID.randomUUID().toString().take(8)}"

        val group = SplitGroup(
            id = groupId,
            ownerId = user.id,
            name = name,
            totalAmount = totalAmount,
            note = note,
            createdTimestamp = System.currentTimeMillis(),
            status = SplitStatus.ACTIVE
        )
        database.splitDao().insertGroup(group)

        val totalMembers = participants.size + 1 // including current user
        val sharePerPerson = if (totalMembers > 0) totalAmount / totalMembers else totalAmount

        val memberList = mutableListOf<GroupMember>()
        // Current user (marked as paid)
        memberList.add(
            GroupMember(
                id = "gm_${UUID.randomUUID().toString().take(8)}",
                groupId = groupId,
                name = "${user.name} (You)",
                contact = user.upiId,
                amountOwed = sharePerPerson,
                paymentStatus = MemberPaymentStatus.PAID,
                paidTimestamp = System.currentTimeMillis()
            )
        )

        for (p in participants) {
            val trimmed = p.trim()
            if (trimmed.isNotEmpty()) {
                memberList.add(
                    GroupMember(
                        id = "gm_${UUID.randomUUID().toString().take(8)}",
                        groupId = groupId,
                        name = trimmed,
                        contact = if (trimmed.contains("@")) trimmed else "$trimmed@payease",
                        amountOwed = sharePerPerson,
                        paymentStatus = MemberPaymentStatus.PENDING,
                        remindersSent = 0
                    )
                )
            }
        }

        database.splitDao().insertMembers(memberList)
        firestoreSync.syncSplitGroup(group, memberList)
        groupId
    }

    suspend fun markMemberAsPaid(memberId: String, groupId: String) = withContext(Dispatchers.IO) {
        database.splitDao().updateMemberPaymentStatus(memberId, MemberPaymentStatus.PAID, System.currentTimeMillis())

        // Check if all are paid -> settle group
        val members = database.splitDao().getMembersForGroupOnce(groupId)
        if (members.isNotEmpty() && members.all { it.paymentStatus == MemberPaymentStatus.PAID || it.id == memberId }) {
            database.splitDao().updateGroupStatus(groupId, SplitStatus.SETTLED)
        }
    }

    suspend fun sendSplitReminder(member: GroupMember, groupName: String) = withContext(Dispatchers.IO) {
        database.splitDao().incrementReminder(member.id)
        val user = database.userDao().getUserProfileOnce()

        val title = "Split Bill Reminder Sent"
        val msg = "₹${member.amountOwed.toInt()} reminder sent for ${member.name} (${groupName})."
        val notif = NotificationItem(
            id = "notif_${UUID.randomUUID().toString().take(8)}",
            userId = user?.id ?: "default",
            title = title,
            message = msg,
            type = NotificationType.SPLIT_BILL_REMINDER
        )
        database.notificationDao().insertNotification(notif)
        NotificationHelper.showNotification(context, title, msg, NotificationType.SPLIT_BILL_REMINDER)
    }

    suspend fun saveScheduledPayment(payment: ScheduledPayment) = withContext(Dispatchers.IO) {
        database.scheduledPaymentDao().insertOrUpdate(payment)
        firestoreSync.syncScheduledPayment(payment)
    }

    suspend fun toggleScheduledPayment(id: String, enabled: Boolean) = withContext(Dispatchers.IO) {
        database.scheduledPaymentDao().setEnabled(id, enabled)
    }

    suspend fun deleteScheduledPayment(id: String) = withContext(Dispatchers.IO) {
        database.scheduledPaymentDao().deleteById(id)
    }

    suspend fun executeScheduledPaymentNow(payment: ScheduledPayment): PaymentResult = withContext(Dispatchers.IO) {
        val user = database.userDao().getUserProfileOnce()
            ?: return@withContext PaymentResult.Failed("User session not found", null)

        val result = paymentEngine.executePayment(
            userId = user.id,
            counterparty = payment.recipient,
            counterpartyUpiId = payment.recipientUpiId,
            amount = payment.amount,
            category = payment.category,
            note = "[Scheduled] ${payment.note.ifEmpty { "Recurring ${payment.frequency.displayName} payment" }}",
            enteredPin = user.upiPin,
            paymentMode = "SCHEDULED_AUTO"
        )

        if (result is PaymentResult.Success) {
            val now = System.currentTimeMillis()
            val nextTime = calculateNextRun(payment.frequency, now)
            database.scheduledPaymentDao().updateExecution(payment.id, now, nextTime)

            val notif = NotificationItem(
                id = "notif_${UUID.randomUUID().toString().take(8)}",
                userId = user.id,
                title = "Scheduled Payment Processed",
                message = "₹${payment.amount.toInt()} scheduled payment to ${payment.recipient} has been processed.",
                type = NotificationType.SCHEDULED_PAYMENT
            )
            database.notificationDao().insertNotification(notif)
        }
        result
    }

    fun calculateNextRun(frequency: PaymentFrequency, baseTime: Long): Long {
        val day = 24 * 3600 * 1000L
        return when (frequency) {
            PaymentFrequency.DAILY -> baseTime + day
            PaymentFrequency.WEEKLY -> baseTime + (7 * day)
            PaymentFrequency.MONTHLY -> baseTime + (30 * day)
            PaymentFrequency.ONE_TIME -> baseTime + (365 * day)
        }
    }

    suspend fun markNotificationRead(id: String) = withContext(Dispatchers.IO) {
        database.notificationDao().markAsRead(id)
    }

    suspend fun markAllNotificationsRead() = withContext(Dispatchers.IO) {
        database.notificationDao().markAllAsRead()
    }

    suspend fun generateAiInsights(): AiSpendingInsight = withContext(Dispatchers.IO) {
        val currentMonth = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
        val transactions = database.transactionDao().getAllTransactions().firstOrNull() ?: emptyList()
        val budget = database.budgetDao().getBudgetForMonthOnce(currentMonth)
        geminiService.analyzeSpendingHabits(transactions, budget)
    }

    suspend fun loadDemoData() = withContext(Dispatchers.IO) {
        val user = DemoDataProvider.getDemoUserProfile()
        val budget = DemoDataProvider.getDemoBudget(user.id)
        val transactions = DemoDataProvider.getDemoTransactions(user.id)
        val (groups, members) = DemoDataProvider.getDemoSplitGroups(user.id)
        val scheduled = DemoDataProvider.getDemoScheduledPayments(user.id)
        val notifs = DemoDataProvider.getDemoNotifications(user.id)

        database.userDao().insertOrUpdateUser(user)
        database.budgetDao().insertOrUpdateBudget(budget)
        database.transactionDao().insertAll(transactions)
        for (g in groups) database.splitDao().insertGroup(g)
        database.splitDao().insertMembers(members)
        database.scheduledPaymentDao().insertAll(scheduled)
        for (n in notifs) database.notificationDao().insertNotification(n)

        firestoreSync.syncUserProfile(user)
        firestoreSync.syncBudget(budget)
    }

    suspend fun resetAllDemoData() = withContext(Dispatchers.IO) {
        database.userDao().clearUser()
        database.transactionDao().clearTransactions()
        database.budgetDao().clearBudgets()
        database.splitDao().clearGroups()
        database.splitDao().clearMembers()
        database.scheduledPaymentDao().clearScheduled()
        database.notificationDao().clearAll()

        loadDemoData()
    }

    suspend fun clearSessionAndLogout() = withContext(Dispatchers.IO) {
        database.userDao().clearUser()
        database.transactionDao().clearTransactions()
        database.budgetDao().clearBudgets()
        database.splitDao().clearGroups()
        database.splitDao().clearMembers()
        database.scheduledPaymentDao().clearScheduled()
        database.notificationDao().clearAll()
    }
}
