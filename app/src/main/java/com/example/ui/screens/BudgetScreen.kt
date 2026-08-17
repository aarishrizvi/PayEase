package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.Budget
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.components.formatCurrency
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetScreen(
    budget: Budget?,
    onSaveBudget: (amount: Double, warningThreshold: Double) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val initialAmount = (budget?.amount ?: 30000.0).toInt().toString()
    val initialThreshold = ((budget?.warningThreshold ?: 0.80) * 100).toInt()

    var budgetLimitInput by remember { mutableStateOf(initialAmount) }
    var warningThresholdPercent by remember { mutableStateOf(initialThreshold.toFloat()) }
    var isSavedNotice by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Monthly Budget Settings", fontWeight = FontWeight.Bold, color = Slate900) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate900)
                    }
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

            // Current status overview
            if (budget != null) {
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
                            Text("Current Utilization", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Slate900)
                            Text(
                                text = "${budget.percentageUsed.toInt()}%",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = when {
                                    budget.isOverBudget -> AccentRed
                                    budget.isNearBudget -> AccentAmber
                                    else -> Indigo600
                                }
                            )
                        }

                        Spacer(modifier = Modifier.height(10.dp))

                        LinearProgressIndicator(
                            progress = { (budget.spentAmount / budget.amount.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(CircleShape),
                            color = when {
                                budget.isOverBudget -> AccentRed
                                budget.isNearBudget -> AccentAmber
                                else -> Indigo600
                            },
                            trackColor = Slate100
                        )

                        Spacer(modifier = Modifier.height(10.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Spent: ${formatCurrency(budget.spentAmount)}", fontSize = 12.sp, color = Slate600)
                            Text("Remaining: ${formatCurrency(budget.remainingAmount)}", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (budget.remainingAmount >= 0) AccentEmerald else AccentRed)
                        }
                    }
                }
            }

            // Edit Limit Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Set Monthly Cap",
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp,
                        color = Slate900
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Specify your target monthly spending ceiling for auto-monitoring.",
                        fontSize = 12.sp,
                        color = Slate400
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedTextField(
                        value = budgetLimitInput,
                        onValueChange = { budgetLimitInput = it },
                        label = { Text("Monthly Budget Limit") },
                        prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = Indigo600) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier.fillMaxWidth().testTag("budget_limit_input")
                    )

                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Warning Alert Trigger",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Slate900
                        )
                        Text(
                            text = "${warningThresholdPercent.toInt()}%",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Indigo600
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Slider(
                        value = warningThresholdPercent,
                        onValueChange = { warningThresholdPercent = it },
                        valueRange = 50f..95f,
                        steps = 8,
                        colors = SliderDefaults.colors(
                            thumbColor = Indigo600,
                            activeTrackColor = Indigo600,
                            inactiveTrackColor = Slate100
                        ),
                        modifier = Modifier.testTag("budget_threshold_slider")
                    )

                    Text(
                        text = "You will receive simulated notifications when spending hits ${warningThresholdPercent.toInt()}% and 100% of this budget.",
                        fontSize = 11.sp,
                        color = Slate400
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val amt = budgetLimitInput.toDoubleOrNull() ?: 30000.0
                    val threshold = (warningThresholdPercent / 100.0).coerceIn(0.5, 0.95)
                    onSaveBudget(amt, threshold)
                    isSavedNotice = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_budget_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo600)
            ) {
                Text("Save Budget Configuration", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            if (isSavedNotice) {
                Text(
                    text = "Budget updated successfully!",
                    color = AccentEmerald,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                )
            }
        }
    }
}
