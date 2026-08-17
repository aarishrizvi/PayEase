package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExpenseCategory
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.ui.components.AcademicSimulationBadge
import com.example.ui.components.TransactionItemRow
import com.example.ui.components.getCategoryColor
import com.example.ui.components.getCategoryIcon
import com.example.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionHistoryScreen(
    transactions: List<Transaction>,
    searchQuery: String,
    selectedCategory: ExpenseCategory?,
    selectedType: TransactionType?,
    selectedStatus: TransactionStatus?,
    onSearchChange: (String) -> Unit,
    onCategorySelect: (ExpenseCategory?) -> Unit,
    onTypeSelect: (TransactionType?) -> Unit,
    onStatusSelect: (TransactionStatus?) -> Unit,
    onTransactionClick: (Transaction) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = "Transaction History",
                        fontWeight = FontWeight.Bold,
                        fontSize = 20.sp,
                        color = Slate900
                    )
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = IndigoSurface
                )
            )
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

            Spacer(modifier = Modifier.height(12.dp))

            // Search Bar (Rounded 2xl, Slate100 border, White surface)
            OutlinedTextField(
                value = searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Search by name, UPI ID, note...", fontSize = 13.sp, color = Slate400) },
                leadingIcon = {
                    Icon(Icons.Default.Search, contentDescription = "Search", tint = Indigo600)
                },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Clear", tint = Slate400)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = Indigo600,
                    unfocusedBorderColor = Slate100
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("tx_search_input")
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Type Filter Chips (All, Debited, Credited, Failed)
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedType == null && selectedStatus == null,
                        onClick = {
                            onTypeSelect(null)
                            onStatusSelect(null)
                        },
                        label = { Text("All", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Indigo600,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Slate600
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Slate100,
                            selectedBorderColor = Indigo600,
                            enabled = true,
                            selected = selectedType == null && selectedStatus == null
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = selectedType == TransactionType.SENT && selectedStatus == null,
                        onClick = {
                            onTypeSelect(TransactionType.SENT)
                            onStatusSelect(null)
                        },
                        label = { Text("Paid (-)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Indigo600,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Slate600
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Slate100,
                            selectedBorderColor = Indigo600,
                            enabled = true,
                            selected = selectedType == TransactionType.SENT && selectedStatus == null
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = selectedType == TransactionType.RECEIVED && selectedStatus == null,
                        onClick = {
                            onTypeSelect(TransactionType.RECEIVED)
                            onStatusSelect(null)
                        },
                        label = { Text("Received (+)", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Indigo600,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Slate600
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Slate100,
                            selectedBorderColor = Indigo600,
                            enabled = true,
                            selected = selectedType == TransactionType.RECEIVED && selectedStatus == null
                        )
                    )
                }

                item {
                    FilterChip(
                        selected = selectedStatus == TransactionStatus.FAILED,
                        onClick = {
                            onTypeSelect(null)
                            onStatusSelect(TransactionStatus.FAILED)
                        },
                        label = { Text("Failed", fontSize = 12.sp, fontWeight = FontWeight.SemiBold) },
                        shape = RoundedCornerShape(12.dp),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = AccentRed,
                            selectedLabelColor = Color.White,
                            containerColor = Color.White,
                            labelColor = Slate600
                        ),
                        border = FilterChipDefaults.filterChipBorder(
                            borderColor = Slate100,
                            selectedBorderColor = AccentRed,
                            enabled = true,
                            selected = selectedStatus == TransactionStatus.FAILED
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Category Filter Row
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    FilterChip(
                        selected = selectedCategory == null,
                        onClick = { onCategorySelect(null) },
                        label = { Text("All Categories", fontSize = 11.sp) },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
                items(ExpenseCategory.values()) { cat ->
                    val isSel = selectedCategory == cat
                    FilterChip(
                        selected = isSel,
                        onClick = { onCategorySelect(if (isSel) null else cat) },
                        label = { Text(cat.displayName, fontSize = 11.sp) },
                        leadingIcon = {
                            Icon(
                                imageVector = getCategoryIcon(cat),
                                contentDescription = cat.displayName,
                                modifier = Modifier.size(14.dp),
                                tint = if (isSel) Color.White else getCategoryColor(cat)
                            )
                        },
                        shape = RoundedCornerShape(10.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Transaction List
            if (transactions.isEmpty()) {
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
                            modifier = Modifier.size(56.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.ReceiptLong,
                                    contentDescription = "Empty",
                                    tint = Indigo600,
                                    modifier = Modifier.size(28.dp)
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                        Text(
                            text = "No matching transactions found",
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = Slate900
                        )
                        Text(
                            text = "Try adjusting your search query or active filter chips.",
                            fontSize = 12.sp,
                            color = Slate400
                        )
                    }
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(transactions, key = { it.id }) { tx ->
                        TransactionItemRow(
                            transaction = tx,
                            onClick = { onTransactionClick(tx) }
                        )
                    }
                }
            }
        }
    }
}
