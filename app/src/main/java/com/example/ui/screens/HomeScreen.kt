package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Budget
import com.example.data.model.ScheduledPayment
import com.example.data.model.Transaction
import com.example.data.model.UserProfile
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.components.MockBankCard
import com.example.ui.components.TransactionItemRow
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
import com.example.ui.theme.*

@Composable
fun HomeScreen(
    userProfile: UserProfile?,
    budget: Budget?,
    recentTransactions: List<Transaction>,
    upcomingScheduled: List<ScheduledPayment>,
    unreadNotifCount: Int,
    isBalanceHidden: Boolean,
    onToggleBalance: () -> Unit,
    onAddFundsClick: () -> Unit,
    onScanQrClick: () -> Unit,
    onSendMoneyClick: () -> Unit,
    onReceiveMoneyClick: () -> Unit,
    onSplitBillClick: () -> Unit,
    onInsightsClick: () -> Unit,
    onScheduledClick: () -> Unit,
    onSeeAllTransactions: () -> Unit,
    onNotificationsClick: () -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    onAboutSimulationClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = userProfile ?: return

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(IndigoSurface)
            .testTag("home_screen_content"),
        contentPadding = PaddingValues(bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // Geometric Balance Top App Header
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Geometric Avatar with White Border & Shadow
                    Surface(
                        shape = CircleShape,
                        color = Color.White,
                        border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(42.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Indigo600),
                            contentAlignment = Alignment.Center
                        ) {
                            val initials = user.name.split(" ")
                                .mapNotNull { it.firstOrNull()?.toString() }
                                .take(2)
                                .joinToString("")
                                .ifEmpty { "PE" }
                            Text(
                                text = initials,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column {
                        Text(
                            text = "WELCOME BACK",
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color = Indigo500,
                            letterSpacing = 0.8.sp
                        )
                        Text(
                            text = user.name,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                    }
                }

                // Notification Icon with Geometric Circle & Badge
                Surface(
                    shape = CircleShape,
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                    shadowElevation = 2.dp,
                    modifier = Modifier
                        .size(42.dp)
                        .clickable { onNotificationsClick() }
                        .testTag("notification_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = Slate600,
                            modifier = Modifier.size(20.dp)
                        )
                        if (unreadNotifCount > 0) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .offset(x = 6.dp, y = (-6).dp)
                                    .background(AccentRed, CircleShape)
                            )
                        }
                    }
                }
            }
        }

        // Academic Notice & Hero Bank Card
        item {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                AcademicSimulationBadge(onAboutClick = onAboutSimulationClick)

                MockBankCard(
                    bankName = user.mockBankName,
                    accountNumber = user.mockAccountNumber,
                    balance = user.mockBalance,
                    upiId = user.upiId,
                    isBalanceHidden = isBalanceHidden,
                    onToggleBalance = onToggleBalance,
                    onAddFundsClick = onAddFundsClick
                )
            }
        }

        // Geometric Balance 4-Action Grid (w-14 h-14 rounded-2xl bg-white border border-slate-100)
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                GeometricGridAction(
                    title = "Scan",
                    icon = Icons.Default.QrCodeScanner,
                    onClick = onScanQrClick,
                    tag = "action_scan_pay"
                )
                GeometricGridAction(
                    title = "Send",
                    icon = Icons.Default.Send,
                    onClick = onSendMoneyClick,
                    tag = "action_send_money"
                )
                GeometricGridAction(
                    title = "Split",
                    icon = Icons.Default.CallSplit,
                    onClick = onSplitBillClick,
                    tag = "action_split_bill"
                )
                GeometricGridAction(
                    title = "Insights",
                    icon = Icons.Default.PieChart,
                    onClick = onInsightsClick,
                    tag = "action_insights"
                )
            }
        }

        // Geometric Balance Budget Status Card
        item {
            if (budget != null) {
                GeometricBudgetCard(
                    budget = budget,
                    onManageClick = onInsightsClick,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // Upcoming Recurring Debits Preview
        item {
            if (upcomingScheduled.isNotEmpty()) {
                GeometricUpcomingScheduledCard(
                    payments = upcomingScheduled.take(2),
                    onManageClick = onScheduledClick,
                    modifier = Modifier.padding(horizontal = 20.dp)
                )
            }
        }

        // Recent Activity Section
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recent Activity",
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                TextButton(
                    onClick = onSeeAllTransactions,
                    modifier = Modifier.testTag("see_all_transactions_button")
                ) {
                    Text(
                        text = "View All",
                        fontSize = 12.sp,
                        color = Indigo600,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        // Recent Transactions List
        if (recentTransactions.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                    shadowElevation = 1.dp
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "No simulated transactions yet. Tap 'Send' to make your first payment.",
                            color = Slate400,
                            fontSize = 13.sp
                        )
                    }
                }
            }
        } else {
            items(recentTransactions.take(4), key = { it.id }) { tx ->
                Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                    TransactionItemRow(
                        transaction = tx,
                        onClick = { onTransactionClick(tx) }
                    )
                }
            }
        }
    }
}

@Composable
fun GeometricGridAction(
    title: String,
    icon: ImageVector,
    onClick: () -> Unit,
    tag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable { onClick() }
            .testTag(tag)
    ) {
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color.White,
            border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
            shadowElevation = 2.dp,
            modifier = Modifier.size(56.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = Indigo600,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = title,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = Slate600
        )
    }
}

@Composable
fun GeometricBudgetCard(
    budget: Budget,
    onManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onManageClick() }
            .testTag("budget_progress_card"),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Budget Status",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = Slate900
                )
                Surface(
                    shape = RoundedCornerShape(100),
                    color = Indigo50
                ) {
                    Text(
                        text = "MONTHLY",
                        color = Indigo600,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = "Spent so far",
                        fontSize = 11.sp,
                        color = Slate400
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = formatCurrency(budget.spentAmount),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900,
                            letterSpacing = (-0.3).sp
                        )
                        Text(
                            text = " / ${formatCurrency(budget.amount)}",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Slate400,
                            modifier = Modifier.padding(bottom = 1.dp, start = 4.dp)
                        )
                    }
                }

                val usedPct = budget.percentageUsed.toInt()
                val statusColor = when {
                    budget.isOverBudget -> AccentRed
                    budget.isNearBudget -> AccentAmber
                    else -> Indigo600
                }

                Text(
                    text = "$usedPct% Used",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = statusColor
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Rounded full progress bar
            LinearProgressIndicator(
                progress = { (budget.spentAmount / budget.amount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(CircleShape),
                color = when {
                    budget.isOverBudget -> AccentRed
                    budget.isNearBudget -> AccentAmber
                    else -> Indigo600
                },
                trackColor = Slate100
            )

            Spacer(modifier = Modifier.height(10.dp))

            Text(
                text = if (budget.isOverBudget)
                    "You've exceeded your monthly spending limit. Review your expenses."
                else if (budget.isNearBudget)
                    "You've reached ${(budget.warningThreshold * 100).toInt()}% of your budget. Spend carefully!"
                else
                    "Your spending is healthy and well within limits this month.",
                fontSize = 10.sp,
                color = Slate600,
                lineHeight = 14.sp
            )
        }
    }
}

@Composable
fun GeometricUpcomingScheduledCard(
    payments: List<ScheduledPayment>,
    onManageClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onManageClick() }
            .testTag("upcoming_scheduled_card"),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
        shadowElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(28.dp)
                            .background(Indigo50, CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Schedule,
                            contentDescription = "Recurring",
                            tint = Indigo600,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Recurring Payments",
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        color = Slate900
                    )
                }
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Manage",
                    tint = Slate400,
                    modifier = Modifier.size(18.dp)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (p in payments) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = p.recipient,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = Slate900
                            )
                            Text(
                                text = "${p.frequency.displayName} • Next: ${formatDateTime(p.nextRun)}",
                                fontSize = 11.sp,
                                color = Slate400
                            )
                        }
                        Text(
                            text = formatCurrency(p.amount),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp,
                            color = Slate900
                        )
                    }
                }
            }
        }
    }
}
