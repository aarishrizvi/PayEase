package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.model.AiSpendingInsight
import com.example.data.model.Budget
import com.example.data.model.ExpenseCategory
import com.example.data.model.GroupMember
import com.example.data.model.NotificationItem
import com.example.data.model.PaymentFrequency
import com.example.data.model.ScheduledPayment
import com.example.data.model.SplitGroup
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.data.model.UserProfile
import com.example.data.remote.FirestoreSyncService
import com.example.data.remote.GeminiAiService
import com.example.data.repository.DemoDataProvider
import com.example.data.repository.PayEaseRepository
import com.example.services.BackgroundScheduler
import com.example.services.NotificationHelper
import com.example.services.PaymentResult
import com.example.services.PaymentSimulationEngine
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.UUID

class PayEaseViewModel(application: Application) : AndroidViewModel(application) {

    private val database = AppDatabase.getDatabase(application)
    private val firestoreSync = FirestoreSyncService()
    private val geminiService = GeminiAiService()
    private val paymentEngine = PaymentSimulationEngine(application, database, firestoreSync)
    val repository = PayEaseRepository(application, database, firestoreSync, geminiService, paymentEngine)
    private val scheduler = BackgroundScheduler(repository)

    val userProfile: StateFlow<UserProfile?> = repository.userProfileFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val allTransactions: StateFlow<List<Transaction>> = repository.allTransactionsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val currentBudget: StateFlow<Budget?> = repository.getBudgetForCurrentMonth()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val splitGroups: StateFlow<List<SplitGroup>> = repository.allSplitGroupsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val groupMembers: StateFlow<List<GroupMember>> = repository.allGroupMembersFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val scheduledPayments: StateFlow<List<ScheduledPayment>> = repository.allScheduledPaymentsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val notifications: StateFlow<List<NotificationItem>> = repository.allNotificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val unreadNotifCount: StateFlow<Int> = repository.unreadNotificationCountFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Transaction Filters
    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _selectedCategoryFilter = MutableStateFlow<ExpenseCategory?>(null)
    val selectedCategoryFilter = _selectedCategoryFilter.asStateFlow()

    private val _selectedTypeFilter = MutableStateFlow<TransactionType?>(null)
    val selectedTypeFilter = _selectedTypeFilter.asStateFlow()

    private val _selectedStatusFilter = MutableStateFlow<TransactionStatus?>(null)
    val selectedStatusFilter = _selectedStatusFilter.asStateFlow()

    val filteredTransactions: StateFlow<List<Transaction>> = combine(
        allTransactions,
        _searchQuery,
        _selectedCategoryFilter,
        _selectedTypeFilter,
        _selectedStatusFilter
    ) { list, query, category, type, status ->
        list.filter { tx ->
            val matchesQuery = query.isBlank() ||
                    tx.counterparty.contains(query, ignoreCase = true) ||
                    tx.counterpartyUpiId.contains(query, ignoreCase = true) ||
                    tx.note.contains(query, ignoreCase = true) ||
                    tx.transactionReference.contains(query, ignoreCase = true)

            val matchesCat = category == null || tx.category == category
            val matchesType = type == null || tx.type == type
            val matchesStatus = status == null || tx.status == status

            matchesQuery && matchesCat && matchesType && matchesStatus
        }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI Spending Insight
    private val _aiInsight = MutableStateFlow<AiSpendingInsight?>(null)
    val aiInsight = _aiInsight.asStateFlow()

    private val _isAiLoading = MutableStateFlow(false)
    val isAiLoading = _isAiLoading.asStateFlow()

    // UI Interactive States
    private val _isBalanceHidden = MutableStateFlow(false)
    val isBalanceHidden = _isBalanceHidden.asStateFlow()

    private val _selectedTransaction = MutableStateFlow<Transaction?>(null)
    val selectedTransaction = _selectedTransaction.asStateFlow()

    private val _paymentResult = MutableStateFlow<PaymentResult?>(null)
    val paymentResult = _paymentResult.asStateFlow()

    private val _isPaymentProcessing = MutableStateFlow(false)
    val isPaymentProcessing = _isPaymentProcessing.asStateFlow()

    private val _feedbackMessage = MutableStateFlow<String?>(null)
    val feedbackMessage = _feedbackMessage.asStateFlow()

    init {
        NotificationHelper.createNotificationChannels(application)
        viewModelScope.launch {
            repository.initializeOrLoadSession()
            scheduler.start()
        }
    }

    override fun onCleared() {
        super.onCleared()
        scheduler.stop()
    }

    fun toggleBalanceVisibility() {
        _isBalanceHidden.value = !_isBalanceHidden.value
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setCategoryFilter(category: ExpenseCategory?) {
        _selectedCategoryFilter.value = category
    }

    fun setTypeFilter(type: TransactionType?) {
        _selectedTypeFilter.value = type
    }

    fun setStatusFilter(status: TransactionStatus?) {
        _selectedStatusFilter.value = status
    }

    fun selectTransaction(tx: Transaction?) {
        _selectedTransaction.value = tx
    }

    fun clearPaymentResult() {
        _paymentResult.value = null
    }

    fun clearFeedback() {
        _feedbackMessage.value = null
    }

    fun executeSendMoney(
        counterparty: String,
        counterpartyUpiId: String,
        amount: Double,
        category: ExpenseCategory,
        note: String,
        pin: String,
        simulateFailure: Boolean,
        onComplete: (PaymentResult) -> Unit
    ) {
        val user = userProfile.value ?: return
        viewModelScope.launch {
            _isPaymentProcessing.value = true
            val result = paymentEngine.executePayment(
                userId = user.id,
                counterparty = counterparty,
                counterpartyUpiId = counterpartyUpiId,
                amount = amount,
                category = category,
                note = note,
                enteredPin = pin,
                forceFailure = simulateFailure,
                paymentMode = if (counterpartyUpiId.contains("qr", ignoreCase = true)) "QR_SCAN" else "UPI_ID"
            )
            _isPaymentProcessing.value = false
            _paymentResult.value = result
            onComplete(result)
        }
    }

    fun executeReceiveMoney(
        senderName: String,
        senderUpiId: String,
        amount: Double,
        note: String,
        onComplete: (PaymentResult) -> Unit
    ) {
        val user = userProfile.value ?: return
        viewModelScope.launch {
            _isPaymentProcessing.value = true
            val result = paymentEngine.simulateIncomingPayment(
                userId = user.id,
                senderName = senderName,
                senderUpiId = senderUpiId,
                amount = amount,
                note = note
            )
            _isPaymentProcessing.value = false
            _paymentResult.value = result
            onComplete(result)
        }
    }

    fun addTestFunds(amount: Double) {
        viewModelScope.launch {
            repository.addTestFunds(amount)
            _feedbackMessage.value = "Added ₹${amount.toInt()} test balance."
        }
    }

    fun updateBudgetSettings(amount: Double, warningThreshold: Double) {
        viewModelScope.launch {
            val current = currentBudget.value
            val user = userProfile.value ?: return@launch
            val month = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())

            val updated = current?.copy(
                amount = amount,
                warningThreshold = warningThreshold
            ) ?: Budget(
                id = "budget_$month",
                userId = user.id,
                month = month,
                amount = amount,
                warningThreshold = warningThreshold,
                spentAmount = 0.0
            )

            repository.updateBudget(updated)
            _feedbackMessage.value = "Monthly budget updated to ₹${amount.toInt()}."
        }
    }

    fun createSplitGroup(name: String, totalAmount: Double, note: String, participants: List<String>) {
        viewModelScope.launch {
            repository.createSplitGroup(name, totalAmount, note, participants)
            _feedbackMessage.value = "Split group '$name' created."
        }
    }

    fun markMemberPaid(memberId: String, groupId: String) {
        viewModelScope.launch {
            repository.markMemberAsPaid(memberId, groupId)
            _feedbackMessage.value = "Marked share as received & settled."
        }
    }

    fun sendSplitReminder(member: GroupMember, groupName: String) {
        viewModelScope.launch {
            repository.sendSplitReminder(member, groupName)
            _feedbackMessage.value = "Reminder simulated for ${member.name} (₹${member.amountOwed.toInt()})."
        }
    }

    fun createScheduledPayment(
        recipient: String,
        upiId: String,
        amount: Double,
        frequency: PaymentFrequency,
        category: ExpenseCategory,
        note: String
    ) {
        val user = userProfile.value ?: return
        viewModelScope.launch {
            val now = System.currentTimeMillis()
            val nextTime = repository.calculateNextRun(frequency, now)
            val payment = ScheduledPayment(
                id = "sched_${UUID.randomUUID().toString().take(8)}",
                userId = user.id,
                recipient = recipient,
                recipientUpiId = upiId,
                amount = amount,
                frequency = frequency,
                nextRun = nextTime,
                lastRun = null,
                category = category,
                note = note,
                enabled = true
            )
            repository.saveScheduledPayment(payment)
            _feedbackMessage.value = "Recurring payment of ₹${amount.toInt()} scheduled."
        }
    }

    fun toggleScheduledPayment(id: String, enabled: Boolean) {
        viewModelScope.launch {
            repository.toggleScheduledPayment(id, enabled)
        }
    }

    fun deleteScheduledPayment(id: String) {
        viewModelScope.launch {
            repository.deleteScheduledPayment(id)
            _feedbackMessage.value = "Scheduled payment deleted."
        }
    }

    fun runScheduledPaymentNow(payment: ScheduledPayment) {
        viewModelScope.launch {
            _isPaymentProcessing.value = true
            val result = repository.executeScheduledPaymentNow(payment)
            _isPaymentProcessing.value = false
            _paymentResult.value = result
            if (result is PaymentResult.Success) {
                _feedbackMessage.value = "Executed scheduled payment of ₹${payment.amount.toInt()}."
            } else if (result is PaymentResult.Failed) {
                _feedbackMessage.value = "Scheduled payment failed: ${result.reason}"
            }
        }
    }

    fun markNotificationRead(id: String) {
        viewModelScope.launch {
            repository.markNotificationRead(id)
        }
    }

    fun markAllNotificationsRead() {
        viewModelScope.launch {
            repository.markAllNotificationsRead()
        }
    }

    fun requestAiSpendingAnalysis() {
        viewModelScope.launch {
            _isAiLoading.value = true
            val insight = repository.generateAiInsights()
            _aiInsight.value = insight
            _isAiLoading.value = false
        }
    }

    fun setupProfile(name: String, phone: String, email: String, upiId: String, initialBalance: Double) {
        viewModelScope.launch {
            val user = UserProfile(
                id = "user_${UUID.randomUUID().toString().take(8)}",
                name = name.ifBlank { "Alex Rivera" },
                phone = phone.ifBlank { "+91 98765 43210" },
                email = email.ifBlank { "alex@payease.demo" },
                upiId = if (upiId.contains("@")) upiId else "${upiId.ifBlank { "alex" }}@payease",
                mockBalance = initialBalance.coerceAtLeast(1000.0),
                isDemoMode = false
            )
            repository.saveUserProfile(user)
            val month = SimpleDateFormat("yyyy-MM", Locale.US).format(Date())
            repository.updateBudget(
                Budget(
                    id = "budget_$month",
                    userId = user.id,
                    month = month,
                    amount = 30000.0,
                    warningThreshold = 0.80,
                    spentAmount = 0.0
                )
            )
        }
    }

    fun loginDemoMode() {
        viewModelScope.launch {
            repository.loadDemoData()
        }
    }

    fun resetDemoData() {
        viewModelScope.launch {
            repository.resetAllDemoData()
            _feedbackMessage.value = "Demo data reset successfully."
        }
    }

    fun logout() {
        viewModelScope.launch {
            repository.clearSessionAndLogout()
        }
    }
}
