package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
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
import com.example.data.model.GroupMember
import com.example.data.model.MemberPaymentStatus
import com.example.data.model.SplitGroup
import com.example.data.model.SplitStatus
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.components.formatCurrency
import com.example.ui.components.formatDateTime
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SplitBillScreen(
    groups: List<SplitGroup>,
    members: List<GroupMember>,
    onCreateGroup: (name: String, amount: Double, note: String, participants: List<String>) -> Unit,
    onSendReminder: (GroupMember, String) -> Unit,
    onMarkPaid: (memberId: String, groupId: String) -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showCreateModal by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Split Bill & Group Expenses", fontWeight = FontWeight.Bold, color = Slate900) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back", tint = Slate900)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = IndigoSurface)
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateModal = true },
                containerColor = Indigo600,
                contentColor = Color.White,
                shape = RoundedCornerShape(18.dp),
                modifier = Modifier.testTag("create_split_group_fab")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Create Group")
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Split", fontWeight = FontWeight.Bold)
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = modifier
                .fillMaxSize()
                .background(IndigoSurface)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
        ) {
            AcademicSimulationBadge()

            Spacer(modifier = Modifier.height(14.dp))

            if (groups.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Surface(
                            shape = CircleShape,
                            color = Indigo50,
                            modifier = Modifier.size(64.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.GroupAdd,
                                    contentDescription = "Split",
                                    tint = Indigo600,
                                    modifier = Modifier.size(32.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No split groups yet",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                        Text(
                            text = "Tap 'New Split' to share expenses with friends.",
                            fontSize = 13.sp,
                            color = Slate400
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 80.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(groups, key = { it.id }) { group ->
                        val groupMembers = members.filter { it.groupId == group.id }
                        SplitGroupCard(
                            group = group,
                            members = groupMembers,
                            onSendReminder = { member -> onSendReminder(member, group.name) },
                            onMarkPaid = { memberId -> onMarkPaid(memberId, group.id) }
                        )
                    }
                }
            }
        }
    }

    if (showCreateModal) {
        CreateSplitModal(
            onDismiss = { showCreateModal = false },
            onCreate = { name, amt, note, parts ->
                onCreateGroup(name, amt, note, parts)
                showCreateModal = false
            }
        )
    }
}

@Composable
fun SplitGroupCard(
    group: SplitGroup,
    members: List<GroupMember>,
    onSendReminder: (GroupMember) -> Unit,
    onMarkPaid: (String) -> Unit
) {
    val isSettled = group.status == SplitStatus.SETTLED || (members.isNotEmpty() && members.all { it.paymentStatus == MemberPaymentStatus.PAID })
    val pendingMembers = members.filter { it.paymentStatus == MemberPaymentStatus.PENDING }

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
        shadowElevation = 2.dp,
        modifier = Modifier.fillMaxWidth().testTag("split_group_card_${group.id}")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = group.name,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Slate900
                    )
                    if (group.note.isNotBlank()) {
                        Text(
                            text = group.note,
                            fontSize = 12.sp,
                            color = Slate400
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(100),
                    color = if (isSettled) Color(0xFFECFDF5) else Indigo50
                ) {
                    Text(
                        text = if (isSettled) "SETTLED" else "${pendingMembers.size} PENDING",
                        color = if (isSettled) AccentEmerald else Indigo600,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "Total Bill: ${formatCurrency(group.totalAmount)}",
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color = Slate900
                )
                Text(
                    text = "${members.size} people",
                    fontSize = 12.sp,
                    color = Slate400
                )
            }

            Spacer(modifier = Modifier.height(14.dp))
            HorizontalDivider(color = Slate100)
            Spacer(modifier = Modifier.height(12.dp))

            // Member list with individual share & reminder triggers
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                for (member in members) {
                    val isPaid = member.paymentStatus == MemberPaymentStatus.PAID
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = member.name,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = Slate900
                            )
                            Text(
                                text = "Share: ${formatCurrency(member.amountOwed)}",
                                fontSize = 11.sp,
                                color = Slate400
                            )
                        }

                        if (isPaid) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFFECFDF5)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.Check, contentDescription = "Paid", tint = AccentEmerald, modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Paid", color = AccentEmerald, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                OutlinedButton(
                                    onClick = { onSendReminder(member) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Indigo600),
                                    border = androidx.compose.foundation.BorderStroke(1.dp, Indigo100),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Icon(Icons.Outlined.Notifications, contentDescription = "Remind", modifier = Modifier.size(12.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Remind", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }

                                Button(
                                    onClick = { onMarkPaid(member.id) },
                                    shape = RoundedCornerShape(10.dp),
                                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = AccentEmerald),
                                    modifier = Modifier.height(32.dp)
                                ) {
                                    Text("Received", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateSplitModal(
    onDismiss: () -> Unit,
    onCreate: (name: String, amount: Double, note: String, participants: List<String>) -> Unit
) {
    var groupName by remember { mutableStateOf("") }
    var totalAmount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var participantsText by remember { mutableStateOf("Rahul Sharma, Priya Patel, Rohan Verma") }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = Color.White,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 12.dp)
                .navigationBarsPadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Text(
                text = "Create Split Expense Group",
                fontSize = 18.sp,
                fontWeight = FontWeight.Bold,
                color = Slate900
            )

            OutlinedTextField(
                value = groupName,
                onValueChange = { groupName = it },
                label = { Text("Expense Title (e.g. Goa Trip Dinner)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("split_title_input")
            )

            OutlinedTextField(
                value = totalAmount,
                onValueChange = { totalAmount = it },
                label = { Text("Total Bill Amount") },
                prefix = { Text("₹ ", fontWeight = FontWeight.Bold, color = Indigo600) },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("split_amount_input")
            )

            OutlinedTextField(
                value = participantsText,
                onValueChange = { participantsText = it },
                label = { Text("Participants (Comma separated names or UPI IDs)") },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth().testTag("split_participants_input")
            )

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note / Description (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            val amt = totalAmount.toDoubleOrNull() ?: 0.0
            val parts = participantsText.split(",").map { it.trim() }.filter { it.isNotEmpty() }
            val count = parts.size + 1
            val perPerson = if (count > 0 && amt > 0) amt / count else 0.0

            if (perPerson > 0) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Indigo50,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Equal Split: ${formatCurrency(perPerson)} per person ($count people)",
                        color = Indigo600,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Button(
                onClick = {
                    if (groupName.isNotBlank() && amt > 0) {
                        onCreate(groupName, amt, note, parts)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("submit_split_group_button"),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Indigo600)
            ) {
                Text("Create & Calculate Shares", fontSize = 15.sp, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}
