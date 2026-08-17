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
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.theme.PurplePrimary

@Composable
fun ProfileSetupScreen(
    onComplete: (name: String, phone: String, email: String, upiId: String, balance: Double) -> Unit,
    modifier: Modifier = Modifier
) {
    var name by remember { mutableStateOf("Alex Rivera") }
    var phone by remember { mutableStateOf("+91 98765 43210") }
    var email by remember { mutableStateOf("alex.rivera@payease.demo") }
    var upiIdHandle by remember { mutableStateOf("alex") }
    var mockInitialBalance by remember { mutableStateOf("50000") }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))
        AcademicSimulationBadge()
        Spacer(modifier = Modifier.height(24.dp))

        Box(
            modifier = Modifier
                .size(72.dp)
                .background(PurplePrimary.copy(alpha = 0.15f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Person,
                contentDescription = "Profile",
                tint = PurplePrimary,
                modifier = Modifier.size(36.dp)
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Setup Simulated UPI Profile",
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onBackground
        )

        Text(
            text = "Link your fictional PayEase Demo Bank account",
            fontSize = 13.sp,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it },
            label = { Text("Full Name") },
            leadingIcon = { Icon(Icons.Default.Badge, contentDescription = "Name", tint = PurplePrimary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("setup_name_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = phone,
            onValueChange = { phone = it },
            label = { Text("Phone Number") },
            leadingIcon = { Icon(Icons.Default.Phone, contentDescription = "Phone", tint = PurplePrimary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("setup_phone_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = upiIdHandle,
            onValueChange = { upiIdHandle = it },
            label = { Text("Choose UPI Handle") },
            suffix = { Text("@payease", fontWeight = FontWeight.Bold, color = PurplePrimary) },
            leadingIcon = { Icon(Icons.Default.AlternateEmail, contentDescription = "UPI ID", tint = PurplePrimary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("setup_upi_handle_input")
        )

        Spacer(modifier = Modifier.height(14.dp))

        OutlinedTextField(
            value = mockInitialBalance,
            onValueChange = { mockInitialBalance = it },
            label = { Text("Mock Demo Bank Starting Balance") },
            prefix = { Text("₹ ") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            leadingIcon = { Icon(Icons.Default.AccountBalance, contentDescription = "Balance", tint = PurplePrimary) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().testTag("setup_initial_balance_input")
        )

        Spacer(modifier = Modifier.height(28.dp))

        Button(
            onClick = {
                val balance = mockInitialBalance.toDoubleOrNull() ?: 50000.0
                onComplete(name, phone, email, "$upiIdHandle@payease", balance)
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
                .testTag("complete_setup_button"),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PurplePrimary)
        ) {
            Text("Link Mock Bank & Open Dashboard", fontSize = 15.sp, fontWeight = FontWeight.Bold)
        }
    }
}
