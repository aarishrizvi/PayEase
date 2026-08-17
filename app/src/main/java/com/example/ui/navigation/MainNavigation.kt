package com.example.ui.navigation

import android.widget.Toast
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.model.Transaction
import com.example.ui.components.NotificationSheet
import com.example.ui.components.TransactionDetailSheet
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.ui.viewmodel.PayEaseViewModel

enum class MainTab(val title: String, val selectedIcon: ImageVector, val unselectedIcon: ImageVector) {
    HOME("Home", Icons.Default.Home, Icons.Outlined.Home),
    HISTORY("History", Icons.Default.ReceiptLong, Icons.Outlined.ReceiptLong),
    CHARTS("Charts", Icons.Default.PieChart, Icons.Outlined.PieChart),
    PROFILE("Profile", Icons.Default.Person, Icons.Outlined.Person)
}

enum class AppScreen {
    AUTH,
    PROFILE_SETUP,
    MAIN_TABS,
    SEND_MONEY,
    RECEIVE_MONEY,
    SCAN_QR,
    SPLIT_BILL,
    SCHEDULED_PAYMENTS,
    BUDGET_SETTINGS
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PayEaseAppNavigation(
    viewModel: PayEaseViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val userProfile by viewModel.userProfile.collectAsStateWithLifecycle()
    val allTransactions by viewModel.allTransactions.collectAsStateWithLifecycle()
    val filteredTransactions by viewModel.filteredTransactions.collectAsStateWithLifecycle()
    val currentBudget by viewModel.currentBudget.collectAsStateWithLifecycle()
    val splitGroups by viewModel.splitGroups.collectAsStateWithLifecycle()
    val groupMembers by viewModel.groupMembers.collectAsStateWithLifecycle()
    val scheduledPayments by viewModel.scheduledPayments.collectAsStateWithLifecycle()
    val notifications by viewModel.notifications.collectAsStateWithLifecycle()
    val unreadNotifCount by viewModel.unreadNotifCount.collectAsStateWithLifecycle()

    val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
    val selectedCategoryFilter by viewModel.selectedCategoryFilter.collectAsStateWithLifecycle()
    val selectedTypeFilter by viewModel.selectedTypeFilter.collectAsStateWithLifecycle()
    val selectedStatusFilter by viewModel.selectedStatusFilter.collectAsStateWithLifecycle()
    val isBalanceHidden by viewModel.isBalanceHidden.collectAsStateWithLifecycle()
    val selectedTransaction by viewModel.selectedTransaction.collectAsStateWithLifecycle()
    val aiInsight by viewModel.aiInsight.collectAsStateWithLifecycle()
    val isAiLoading by viewModel.isAiLoading.collectAsStateWithLifecycle()
    val feedbackMessage by viewModel.feedbackMessage.collectAsStateWithLifecycle()

    var currentScreen by remember { mutableStateOf(AppScreen.MAIN_TABS) }
    var currentTab by remember { mutableStateOf(MainTab.HOME) }
    var sendInitialRecipient by remember { mutableStateOf("") }
    var sendInitialAmount by remember { mutableStateOf("") }
    var showNotificationSheet by remember { mutableStateOf(false) }

    LaunchedEffect(userProfile) {
        if (userProfile == null) {
            currentScreen = AppScreen.AUTH
        } else if (currentScreen == AppScreen.AUTH) {
            currentScreen = AppScreen.MAIN_TABS
        }
    }

    LaunchedEffect(feedbackMessage) {
        feedbackMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
            viewModel.clearFeedback()
        }
    }

    Box(modifier = modifier.fillMaxSize().background(IndigoSurface)) {
        when (currentScreen) {
            AppScreen.AUTH -> {
                AuthScreen(
                    onLoginSuccess = {
                        if (userProfile == null) {
                            currentScreen = AppScreen.PROFILE_SETUP
                        } else {
                            currentScreen = AppScreen.MAIN_TABS
                        }
                    },
                    onDemoModeClick = {
                        viewModel.loginDemoMode()
                        currentScreen = AppScreen.MAIN_TABS
                    }
                )
            }

            AppScreen.PROFILE_SETUP -> {
                ProfileSetupScreen(
                    onComplete = { name, phone, email, upiId, balance ->
                        viewModel.setupProfile(name, phone, email, upiId, balance)
                        currentScreen = AppScreen.MAIN_TABS
                    }
                )
            }

            AppScreen.SEND_MONEY -> {
                SendMoneyScreen(
                    userProfile = userProfile,
                    initialRecipientUpi = sendInitialRecipient,
                    initialAmount = sendInitialAmount,
                    onBack = {
                        sendInitialRecipient = ""
                        sendInitialAmount = ""
                        currentScreen = AppScreen.MAIN_TABS
                    },
                    onExecutePayment = { counterparty, counterpartyUpiId, amount, category, note, pin, simulateFailure, onComplete ->
                        viewModel.executeSendMoney(counterparty, counterpartyUpiId, amount, category, note, pin, simulateFailure, onComplete)
                    }
                )
            }

            AppScreen.RECEIVE_MONEY -> {
                ReceiveMoneyScreen(
                    userProfile = userProfile,
                    onBack = { currentScreen = AppScreen.MAIN_TABS },
                    onSimulateReceive = { sender, upi, amt, note, onComplete ->
                        viewModel.executeReceiveMoney(sender, upi, amt, note, onComplete)
                    }
                )
            }

            AppScreen.SCAN_QR -> {
                QrScannerScreen(
                    onQrScanned = { scannedUpi, scannedAmt ->
                        sendInitialRecipient = scannedUpi
                        sendInitialAmount = scannedAmt
                        currentScreen = AppScreen.SEND_MONEY
                    },
                    onBack = { currentScreen = AppScreen.MAIN_TABS }
                )
            }

            AppScreen.SPLIT_BILL -> {
                SplitBillScreen(
                    groups = splitGroups,
                    members = groupMembers,
                    onCreateGroup = { name, amt, note, parts ->
                        viewModel.createSplitGroup(name, amt, note, parts)
                    },
                    onSendReminder = { member, groupName ->
                        viewModel.sendSplitReminder(member, groupName)
                    },
                    onMarkPaid = { memId, grpId ->
                        viewModel.markMemberPaid(memId, grpId)
                    },
                    onBack = { currentScreen = AppScreen.MAIN_TABS }
                )
            }

            AppScreen.SCHEDULED_PAYMENTS -> {
                ScheduledPaymentsScreen(
                    payments = scheduledPayments,
                    onToggle = { id, enabled -> viewModel.toggleScheduledPayment(id, enabled) },
                    onDelete = { id -> viewModel.deleteScheduledPayment(id) },
                    onRunNow = { payment -> viewModel.runScheduledPaymentNow(payment) },
                    onCreate = { rec, upi, amt, freq, cat, note ->
                        viewModel.createScheduledPayment(rec, upi, amt, freq, cat, note)
                    },
                    onBack = { currentScreen = AppScreen.MAIN_TABS }
                )
            }

            AppScreen.BUDGET_SETTINGS -> {
                BudgetScreen(
                    budget = currentBudget,
                    onSaveBudget = { amt, threshold ->
                        viewModel.updateBudgetSettings(amt, threshold)
                    },
                    onBack = { currentScreen = AppScreen.MAIN_TABS }
                )
            }

            AppScreen.MAIN_TABS -> {
                Scaffold(
                    bottomBar = {
                        GeometricBottomNavigationBar(
                            selectedTab = currentTab,
                            onTabSelected = { currentTab = it }
                        )
                    }
                ) { innerPadding ->
                    Box(modifier = Modifier.fillMaxSize().padding(innerPadding)) {
                        when (currentTab) {
                            MainTab.HOME -> {
                                HomeScreen(
                                    userProfile = userProfile,
                                    budget = currentBudget,
                                    recentTransactions = allTransactions,
                                    upcomingScheduled = scheduledPayments,
                                    unreadNotifCount = unreadNotifCount,
                                    isBalanceHidden = isBalanceHidden,
                                    onToggleBalance = { viewModel.toggleBalanceVisibility() },
                                    onAddFundsClick = { viewModel.addTestFunds(5000.0) },
                                    onScanQrClick = { currentScreen = AppScreen.SCAN_QR },
                                    onSendMoneyClick = {
                                        sendInitialRecipient = ""
                                        sendInitialAmount = ""
                                        currentScreen = AppScreen.SEND_MONEY
                                    },
                                    onReceiveMoneyClick = { currentScreen = AppScreen.RECEIVE_MONEY },
                                    onSplitBillClick = { currentScreen = AppScreen.SPLIT_BILL },
                                    onInsightsClick = { currentTab = MainTab.CHARTS },
                                    onScheduledClick = { currentScreen = AppScreen.SCHEDULED_PAYMENTS },
                                    onSeeAllTransactions = { currentTab = MainTab.HISTORY },
                                    onNotificationsClick = { showNotificationSheet = true },
                                    onTransactionClick = { tx -> viewModel.selectTransaction(tx) },
                                    onAboutSimulationClick = { currentTab = MainTab.PROFILE }
                                )
                            }

                            MainTab.HISTORY -> {
                                TransactionHistoryScreen(
                                    transactions = filteredTransactions,
                                    searchQuery = searchQuery,
                                    selectedCategory = selectedCategoryFilter,
                                    selectedType = selectedTypeFilter,
                                    selectedStatus = selectedStatusFilter,
                                    onSearchChange = { viewModel.setSearchQuery(it) },
                                    onCategorySelect = { viewModel.setCategoryFilter(it) },
                                    onTypeSelect = { viewModel.setTypeFilter(it) },
                                    onStatusSelect = { viewModel.setStatusFilter(it) },
                                    onTransactionClick = { tx -> viewModel.selectTransaction(tx) }
                                )
                            }

                            MainTab.CHARTS -> {
                                ExpenseInsightsScreen(
                                    transactions = allTransactions,
                                    budget = currentBudget,
                                    aiInsight = aiInsight,
                                    isAiLoading = isAiLoading,
                                    onRequestAiAnalysis = { viewModel.requestAiSpendingAnalysis() },
                                    onManageBudgetClick = { currentScreen = AppScreen.BUDGET_SETTINGS }
                                )
                            }

                            MainTab.PROFILE -> {
                                ProfileScreen(
                                    userProfile = userProfile,
                                    onAddFunds = { amt -> viewModel.addTestFunds(amt) },
                                    onResetDemoData = { viewModel.resetDemoData() },
                                    onOpenQr = { currentScreen = AppScreen.RECEIVE_MONEY },
                                    onLogout = {
                                        viewModel.logout()
                                        currentScreen = AppScreen.AUTH
                                    }
                                )
                            }
                        }
                    }
                }
            }
        }

        // Global Transaction Detail Modal
        if (selectedTransaction != null) {
            TransactionDetailSheet(
                transaction = selectedTransaction,
                onDismiss = { viewModel.selectTransaction(null) }
            )
        }

        // Global Notifications Modal
        if (showNotificationSheet) {
            NotificationSheet(
                notifications = notifications,
                onMarkAllRead = { viewModel.markAllNotificationsRead() },
                onDismiss = { showNotificationSheet = false }
            )
        }
    }
}

/**
 * Geometric Balance Bottom Navigation Bar
 * Features high-contrast White bar, Slate-100 top border, Indigo-600 active pill with white icon
 */
@Composable
fun GeometricBottomNavigationBar(
    selectedTab: MainTab,
    onTabSelected: (MainTab) -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
        shadowElevation = 8.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(vertical = 10.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            for (tab in MainTab.values()) {
                val isSelected = selectedTab == tab

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .clickable { onTabSelected(tab) }
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                        .testTag("nav_tab_${tab.name.lowercase()}")
                ) {
                    if (isSelected) {
                        // Geometric Balance active pill: w-12 h-8 rounded-full bg-indigo-600
                        Surface(
                            shape = RoundedCornerShape(100),
                            color = Indigo600,
                            modifier = Modifier.size(width = 48.dp, height = 30.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = tab.selectedIcon,
                                    contentDescription = tab.title,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier.size(width = 48.dp, height = 30.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = tab.unselectedIcon,
                                contentDescription = tab.title,
                                tint = Slate400,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(3.dp))

                    Text(
                        text = tab.title,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        color = if (isSelected) Indigo600 else Slate400
                    )
                }
            }
        }
    }
}
