package com.example.ui.screens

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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.UserProfile
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.components.formatCurrency
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userProfile: UserProfile?,
    onAddFunds: (Double) -> Unit,
    onResetDemoData: () -> Unit,
    onOpenQr: () -> Unit,
    onLogout: () -> Unit,
    modifier: Modifier = Modifier
) {
    val user = userProfile ?: return
    var showAboutDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile & Settings", fontWeight = FontWeight.Bold, color = Slate900) },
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
            AcademicSimulationBadge(onAboutClick = { showAboutDialog = true })

            // User Identity Card in Geometric Balance Style
            Surface(
                shape = RoundedCornerShape(28.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth().testTag("profile_identity_card")
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Surface(
                                shape = CircleShape,
                                color = Color.White,
                                border = androidx.compose.foundation.BorderStroke(2.dp, Color.White),
                                shadowElevation = 3.dp,
                                modifier = Modifier.size(54.dp)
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
                                        fontSize = 18.sp
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column {
                                Text(
                                    text = user.name,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = Slate900
                                )
                                Text(
                                    text = user.phone,
                                    fontSize = 12.sp,
                                    color = Slate400
                                )
                                Text(
                                    text = user.upiId,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Indigo600
                                )
                            }
                        }

                        IconButton(
                            onClick = onOpenQr,
                            modifier = Modifier
                                .size(44.dp)
                                .background(Indigo50, CircleShape)
                        ) {
                            Icon(Icons.Default.QrCode2, contentDescription = "My QR", tint = Indigo600)
                        }
                    }
                }
            }

            // Sandbox Demo Bank Controls Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .background(Indigo50, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.AccountBalance, contentDescription = "Bank", tint = Indigo600, modifier = Modifier.size(18.dp))
                        }
                        Spacer(modifier = Modifier.width(10.dp))
                        Column {
                            Text("PayEase Demo Bank Sandbox", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Slate900)
                            Text("Simulated Balance: ${formatCurrency(user.mockBalance)}", fontSize = 12.sp, color = Slate400)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    Text("Add Test Funds to Sandbox:", fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Slate600)
                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onAddFunds(5000.0) },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo50, contentColor = Indigo600)
                        ) {
                            Text("+ ₹5,000", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onAddFunds(25000.0) },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo50, contentColor = Indigo600)
                        ) {
                            Text("+ ₹25,000", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }

                        Button(
                            onClick = { onAddFunds(50000.0) },
                            modifier = Modifier.weight(1f).height(40.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Indigo50, contentColor = Indigo600)
                        ) {
                            Text("+ ₹50,000", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // App Options
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = Color.White,
                border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
                shadowElevation = 2.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    ProfileOptionRow(
                        icon = Icons.Outlined.Info,
                        title = "About PayEase Academic Project",
                        subtitle = "Architecture, simulated flows, & technologies",
                        onClick = { showAboutDialog = true }
                    )

                    ProfileOptionRow(
                        icon = Icons.Outlined.RestartAlt,
                        title = "Reset All Demo Data",
                        subtitle = "Restore initial transactions and sample balances",
                        onClick = onResetDemoData
                    )

                    ProfileOptionRow(
                        icon = Icons.Outlined.Logout,
                        title = "Logout / Switch User",
                        subtitle = "Return to login screen",
                        iconColor = AccentRed,
                        onClick = onLogout
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }
    }

    if (showAboutDialog) {
        AlertDialog(
            onDismissRequest = { showAboutDialog = false },
            title = { Text("About PayEase Simulator", fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "PayEase is a simulated UPI digital payment and personal finance management application developed exclusively for academic demonstration.",
                        fontSize = 13.sp,
                        color = Slate600
                    )
                    Text(
                        text = "• Real money is NOT processed.\n• Live NPCI / bank switches are NOT connected.\n• Payments, errors, and push notifications operate in self-contained sandbox mode.\n• Data is cached locally in Room Database with Cloud Firestore synchronization and Gemini AI expense analysis.",
                        fontSize = 12.sp,
                        color = Slate600
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { showAboutDialog = false }) {
                    Text("Close", fontWeight = FontWeight.Bold, color = Indigo600)
                }
            },
            shape = RoundedCornerShape(20.dp),
            containerColor = Color.White
        )
    }
}

@Composable
fun ProfileOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    iconColor: Color = Indigo600,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(38.dp)
                .background(iconColor.copy(alpha = 0.1f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(imageVector = icon, contentDescription = title, tint = iconColor, modifier = Modifier.size(20.dp))
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(text = title, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Slate900)
            Text(text = subtitle, fontSize = 11.sp, color = Slate400)
        }

        Icon(Icons.Default.ChevronRight, contentDescription = "Go", tint = Slate400, modifier = Modifier.size(18.dp))
    }
}
