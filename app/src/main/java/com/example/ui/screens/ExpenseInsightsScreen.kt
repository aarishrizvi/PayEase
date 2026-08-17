package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.AiSpendingInsight
import com.example.data.model.Budget
import com.example.data.model.ExpenseCategory
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.getCategoryColor
import com.example.ui.components.getCategoryIcon
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseInsightsScreen(
    transactions: List<Transaction>,
    budget: Budget?,
    aiInsight: AiSpendingInsight?,
    isAiLoading: Boolean,
    onRequestAiAnalysis: () -> Unit,
    onManageBudgetClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val successfulTxs = transactions.filter { it.status == TransactionStatus.SUCCESS }
    val totalExpense = successfulTxs.filter { it.type == TransactionType.SENT }.sumOf { it.amount }
    val totalIncome = successfulTxs.filter { it.type == TransactionType.RECEIVED }.sumOf { it.amount }
    val netSavings = totalIncome - totalExpense

    // Category breakdown
    val categoryTotals = successfulTxs
        .filter { it.type == TransactionType.SENT }
        .groupBy { it.category }
        .mapValues { (_, txs) -> txs.sumOf { it.amount } }
        .toList()
        .sortedByDescending { it.second }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Expense Insights & Analytics",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Slate900
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IndigoSurface)
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(IndigoSurface)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AcademicSimulationBadge()

            // Summary Metric Cards in Geometric Balance Grid
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Outflow Card
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFFFEF2F2), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowUpward,
                                    contentDescription = "Expense",
                                    tint = AccentRed,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Outflow", fontSize = 11.sp, color = Slate400, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatCurrency(totalExpense),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Slate900
                        )
                        Text("${successfulTxs.count { it.type == TransactionType.SENT }} debits", fontSize = 10.sp, color = Slate400)
                    }
                }

                // Inflow Card
                Surface(
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(24.dp),
                    color = Color.White,
                    border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                    shadowElevation = 2.dp
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(24.dp)
                                    .background(Color(0xFFECFDF5), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.ArrowDownward,
                                    contentDescription = "Income",
                                    tint = AccentEmerald,
                                    modifier = Modifier.size(14.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Inflow", fontSize = 11.sp, color = Slate400, fontWeight = FontWeight.SemiBold)
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = formatCurrency(totalIncome),
                            fontSize = 18.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = AccentEmerald
                        )
                        Text("${successfulTxs.count { it.type == TransactionType.RECEIVED }} credits", fontSize = 10.sp, color = Slate400)
                    }
                }
            }

            // Gemini AI Spending Insights Engine Hero Box
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.5.dp, Indigo100),
                shadowElevation = 4.dp,
                modifier = Modifier.fillMaxWidth().testTag("gemini_ai_insights_card")
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Indigo50.copy(alpha = 0.5f), Color.White)
                            )
                        )
                        .padding(20.dp)
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Surface(
                                    shape = RoundedCornerShape(12.dp),
                                    color = Indigo600,
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = Icons.Default.AutoAwesome,
                                            contentDescription = "Gemini AI",
                                            tint = Color.White,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = "Smart AI Spending Engine",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 15.sp,
                                        color = Slate900
                                    )
                                    Text(
                                        text = "Powered by Gemini AI",
                                        fontSize = 11.sp,
                                        color = Indigo500,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }

                            Button(
                                onClick = onRequestAiAnalysis,
                                enabled = !isAiLoading,
                                colors = ButtonDefaults.buttonColors(containerColor = Indigo600),
                                shape = RoundedCornerShape(12.dp),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                                modifier = Modifier.testTag("run_ai_analysis_btn")
                            ) {
                                if (isAiLoading) {
                                    CircularProgressIndicator(color = Color.White, modifier = Modifier.size(16.dp), strokeWidth = 2.dp)
                                } else {
                                    Icon(Icons.Default.Refresh, contentDescription = "Analyze", modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Analyze", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(14.dp))

                        if (aiInsight != null) {
                            // Health Score & Summary
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(100),
                                    color = when {
                                        aiInsight.budgetHealthScore >= 75 -> Color(0xFFDCFCE7)
                                        aiInsight.budgetHealthScore >= 50 -> Color(0xFFFEF3C7)
                                        else -> Color(0xFFFEE2E2)
                                    }
                                ) {
                                    Text(
                                        text = "Health Score: ${aiInsight.budgetHealthScore}/100",
                                        fontWeight = FontWeight.ExtraBold,
                                        fontSize = 12.sp,
                                        color = when {
                                            aiInsight.budgetHealthScore >= 75 -> Color(0xFF166534)
                                            aiInsight.budgetHealthScore >= 50 -> Color(0xFF92400E)
                                            else -> Color(0xFF991B1B)
                                        },
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                    )
                                }

                                Text(
                                    text = "Est. Month-End: ${formatCurrency(aiInsight.predictedEndOfMonthSpend)}",
                                    fontSize = 11.sp,
                                    color = Slate600,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = aiInsight.summary,
                                fontSize = 13.sp,
                                color = Slate900,
                                lineHeight = 18.sp
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Actionable Recommendations:",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = Indigo600
                            )

                            Spacer(modifier = Modifier.height(6.dp))

                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                for (tip in aiInsight.savingsTips) {
                                    Row(verticalAlignment = Alignment.Top) {
                                        Text("• ", color = Indigo600, fontWeight = FontWeight.Bold)
                                        Text(tip, fontSize = 12.sp, color = Slate600, lineHeight = 16.sp)
                                    }
                                }
                            }
                        } else {
                            Text(
                                text = "Tap 'Analyze' to generate predictive expense breakdown, risk alerts, and optimization recommendations with Gemini AI.",
                                fontSize = 12.sp,
                                color = Slate600,
                                lineHeight = 17.sp
                            )
                        }
                    }
                }
            }

            // Category Spending Breakdown
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Category Breakdown",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp,
                            color = Slate900
                        )
                        Text(
                            text = "${categoryTotals.size} categories",
                            fontSize = 12.sp,
                            color = Slate400
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (categoryTotals.isEmpty()) {
                        Text(
                            text = "No debit transactions recorded this month.",
                            color = Slate400,
                            fontSize = 13.sp
                        )
                    } else {
                        val maxCatSpend = categoryTotals.maxOf { it.second }.coerceAtLeast(1.0)
                        Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                            for ((category, amount) in categoryTotals) {
                                val catColor = getCategoryColor(category)
                                val pct = ((amount / totalExpense.coerceAtLeast(1.0)) * 100).toInt()

                                Column {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Box(
                                                modifier = Modifier
                                                    .size(28.dp)
                                                    .background(catColor.copy(alpha = 0.12f), RoundedCornerShape(8.dp)),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = getCategoryIcon(category),
                                                    contentDescription = category.displayName,
                                                    tint = catColor,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(
                                                text = category.displayName,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.SemiBold,
                                                color = Slate900
                                            )
                                        }

                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(
                                                text = formatCurrency(amount),
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = Slate900
                                            )
                                            Spacer(modifier = Modifier.width(6.dp))
                                            Text(
                                                text = "($pct%)",
                                                fontSize = 11.sp,
                                                color = Slate400
                                            )
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(6.dp))

                                    LinearProgressIndicator(
                                        progress = { (amount / maxCatSpend).toFloat().coerceIn(0f, 1f) },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(6.dp)
                                            .clip(CircleShape),
                                        color = catColor,
                                        trackColor = Slate100
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
