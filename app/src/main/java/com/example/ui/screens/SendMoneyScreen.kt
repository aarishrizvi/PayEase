package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExpenseCategory
import com.example.data.model.Transaction
import com.example.data.model.UserProfile
import com.example.services.PaymentResult
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.components.SimulationPinDialog
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
import com.example.ui.components.getCategoryColor
import com.example.ui.components.getCategoryIcon
import com.example.ui.theme.AccentGreen
import com.example.ui.theme.AccentRed
import com.example.ui.theme.PurplePrimary

data class ContactItem(val name: String, val upiId: String, val avatarBg: Color)

val sampleContacts = listOf(
    ContactItem("Rahul Sharma", "rahul.s@okhdfcbank", Color(0xFF3B82F6)),
    ContactItem("Priya Patel", "priya.p@okaxis", Color(0xFFEC4899)),
    ContactItem("Swiggy Gourmet", "swiggy@icici", Color(0xFFF97316)),
    ContactItem("Starbucks Coffee", "starbucks.india@icici", Color(0xFF10B981)),
    ContactItem("Uber India", "uber.rides@axisbank", Color(0xFF1E293B)),
    ContactItem("Landlord Rentals", "sharma.rent@icici", Color(0xFF8B5CF6))
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SendMoneyScreen(
    userProfile: UserProfile?,
    initialRecipientUpi: String = "",
    initialAmount: String = "",
    onBack: () -> Unit,
    onExecutePayment: (
        counterparty: String,
        counterpartyUpiId: String,
        amount: Double,
        category: ExpenseCategory,
        note: String,
        pin: String,
        simulateFailure: Boolean,
        onComplete: (PaymentResult) -> Unit
    ) -> Unit,
    modifier: Modifier = Modifier
) {
    val user = userProfile ?: return

    var recipientInput by remember { mutableStateOf(initialRecipientUpi) }
    var recipientName by remember { mutableStateOf("") }
    var amountInput by remember { mutableStateOf(initialAmount) }
    var selectedCategory by remember { mutableStateOf(ExpenseCategory.FOOD) }
    var noteInput by remember { mutableStateOf("") }
    var simulateFailure by remember { mutableStateOf(false) }

    var showPinSheet by remember { mutableStateOf(false) }
    var isProcessing by remember { mutableStateOf(false) }
    var paymentReceipt by remember { mutableStateOf<PaymentResult?>(null) }
    var validationError by remember { mutableStateOf<String?>(null) }

    // If initialRecipient was provided (e.g. from QR scan)
    LaunchedEffect(initialRecipientUpi) {
        if (initialRecipientUpi.isNotBlank()) {
            recipientInput = initialRecipientUpi
            val matched = sampleContacts.find { it.upiId.equals(initialRecipientUpi, ignoreCase = true) }
            recipientName = matched?.name ?: initialRecipientUpi.substringBefore("@")
        }
    }

    if (paymentReceipt != null) {
        PaymentReceiptView(
            result = paymentReceipt!!,
            onDone = {
                paymentReceipt = null
                onBack()
            }
        )
        return
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Send Money via UPI", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.background
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            AcademicSimulationBadge()

            // Sender Account Indicator
            Card(
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Default.AccountBalance,
                            contentDescription = "Bank",
                            tint = PurplePrimary,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text(
                                text = "Debiting ${user.mockBankName}",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = "Avail: ${formatCurrency(user.mockBalance)}",
                                fontSize = 12.sp,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = PurplePrimary.copy(alpha = 0.1f)
                    ) {
                        Text(
                            text = "A/c 8492",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = PurplePrimary,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
            }

            // Quick Recent Contacts
            Text(
                text = "Frequent Contacts",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(sampleContacts) { contact ->
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable {
                                recipientInput = contact.upiId
                                recipientName = contact.name
                                validationError = null
                            }
                            .width(72.dp)
                            .testTag("contact_chip_${contact.name.replace(" ", "_")}")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .background(contact.avatarBg, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = contact.name.take(1),
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = contact.name.substringBefore(" "),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            maxLines = 1
                        )
                    }
                }
            }

            // Recipient Input
            OutlinedTextField(
                value = recipientInput,
                onValueChange = {
                    recipientInput = it
                    val matched = sampleContacts.find { c -> c.upiId.equals(it, ignoreCase = true) }
                    recipientName = matched?.name ?: it.substringBefore("@")
                    validationError = null
                },
                label = { Text("Recipient UPI ID or Phone") },
                placeholder = { Text("e.g. rahul.s@okhdfcbank") },
                leadingIcon = {
                    Icon(Icons.Default.AlternateEmail, contentDescription = "Recipient", tint = PurplePrimary)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("recipient_upi_input")
            )

            // Amount Input with Quick Suggestion Chips
            OutlinedTextField(
                value = amountInput,
                onValueChange = {
                    amountInput = it
                    validationError = null
                },
                label = { Text("Enter Amount") },
                prefix = { Text("₹ ", fontWeight = FontWeight.Bold, fontSize = 20.sp, color = PurplePrimary) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_amount_input")
            )

            // Quick Amount Chips
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOf("+100", "+500", "+1000", "+2000")
                for (chip in chips) {
                    SuggestionChip(
                        onClick = {
                            val addVal = chip.replace("+", "").toDoubleOrNull() ?: 0.0
                            val currVal = amountInput.toDoubleOrNull() ?: 0.0
                            amountInput = (currVal + addVal).toInt().toString()
                            validationError = null
                        },
                        label = { Text("₹$chip", fontSize = 12.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            // Category Selection
            Text(
                text = "Expense Category",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onBackground
            )

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(ExpenseCategory.values()) { cat ->
                    val isSelected = selectedCategory == cat
                    val catColor = getCategoryColor(cat)
                    FilterChip(
                        selected = isSelected,
                        onClick = { selectedCategory = cat },
                        label = { Text(cat.displayName, fontSize = 12.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = getCategoryIcon(cat),
                                contentDescription = cat.displayName,
                                modifier = Modifier.size(16.dp),
                                tint = if (isSelected) Color.White else catColor
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = PurplePrimary,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }

            // Optional Note / Remarks
            OutlinedTextField(
                value = noteInput,
                onValueChange = { noteInput = it },
                label = { Text("Note / Message (Optional)") },
                placeholder = { Text("e.g. Dinner share, Groceries, Rent") },
                leadingIcon = {
                    Icon(Icons.Default.EditNote, contentDescription = "Note", tint = PurplePrimary)
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("send_note_input")
            )

            // Simulation Error Testing Toggle
            Card(
                shape = RoundedCornerShape(14.dp),
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFECACA))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Test Error Simulation",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFF991B1B)
                        )
                        Text(
                            text = "Force bank switch decline state",
                            fontSize = 11.sp,
                            color = Color(0xFFB91C1C)
                        )
                    }
                    Switch(
                        checked = simulateFailure,
                        onCheckedChange = { simulateFailure = it },
                        modifier = Modifier.testTag("toggle_simulate_failure")
                    )
                }
            }

            if (validationError != null) {
                Text(
                    text = validationError!!,
                    color = AccentRed,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = {
                    val amt = amountInput.toDoubleOrNull()
                    if (recipientInput.isBlank()) {
                        validationError = "Please enter a valid recipient UPI ID or phone number."
                        return@Button
                    }
                    if (amt == null || amt <= 0) {
                        validationError = "Please enter a valid amount greater than ₹0."
                        return@Button
                    }
                    validationError = null
                    showPinSheet = true
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("proceed_to_pay_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
            ) {
                Text("Proceed to Pay", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showPinSheet) {
        val amt = amountInput.toDoubleOrNull() ?: 0.0
        val targetName = if (recipientName.isNotBlank()) recipientName else recipientInput
        SimulationPinDialog(
            amount = amt,
            counterparty = targetName,
            isProcessing = isProcessing,
            onPinEntered = { enteredPin ->
                isProcessing = true
                onExecutePayment(
                    targetName,
                    recipientInput,
                    amt,
                    selectedCategory,
                    noteInput,
                    enteredPin,
                    simulateFailure
                ) { result ->
                    isProcessing = false
                    showPinSheet = false
                    paymentReceipt = result
                }
            },
            onDismiss = { showPinSheet = false }
        )
    }
}

@Composable
fun PaymentReceiptView(
    result: PaymentResult,
    onDone: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        when (result) {
            is PaymentResult.Success -> {
                val tx = result.transaction
                Surface(
                    shape = CircleShape,
                    color = AccentGreen.copy(alpha = 0.15f),
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = "Success",
                            tint = AccentGreen,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Payment Successful",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = formatCurrency(tx.amount),
                    fontSize = 36.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Text(
                    text = "Paid to ${tx.counterparty}",
                    fontSize = 15.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Spacer(modifier = Modifier.height(24.dp))

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    border = androidx.compose.foundation.BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(18.dp)) {
                        ReceiptRow("Recipient UPI ID", tx.counterpartyUpiId)
                        ReceiptRow("Category", tx.category.displayName)
                        if (tx.note.isNotBlank()) ReceiptRow("Note", tx.note)
                        ReceiptRow("Txn Reference", tx.transactionReference, true)
                        ReceiptRow("UTR Number", tx.utrNumber, true)
                        ReceiptRow("Updated Mock Balance", formatCurrency(result.newBalance))
                        ReceiptRow("Time", formatDateTime(tx.timestamp))
                    }
                }
            }

            is PaymentResult.Failed -> {
                Surface(
                    shape = CircleShape,
                    color = AccentRed.copy(alpha = 0.15f),
                    modifier = Modifier.size(80.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Default.Cancel,
                            contentDescription = "Failed",
                            tint = AccentRed,
                            modifier = Modifier.size(54.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                Text(
                    text = "Payment Failed",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = AccentRed
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = result.reason,
                    fontSize = 14.sp,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center
                )

                if (result.transaction != null) {
                    Spacer(modifier = Modifier.height(20.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            ReceiptRow("Attempted Amount", formatCurrency(result.transaction.amount))
                            ReceiptRow("To", result.transaction.counterparty)
                            ReceiptRow("Ref", result.transaction.transactionReference, true)
                        }
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onDone,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("receipt_done_button"),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
        ) {
            Text("Done", fontSize = 16.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun ReceiptRow(label: String, value: String, isMono: Boolean = false) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 5.dp),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, fontSize = 13.sp, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(
            text = value,
            fontSize = 13.sp,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.onSurface,
            fontFamily = if (isMono) androidx.compose.ui.text.font.FontFamily.Monospace else androidx.compose.ui.text.font.FontFamily.Default
        )
    }
}
