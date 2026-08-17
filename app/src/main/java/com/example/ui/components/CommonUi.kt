package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.ExpenseCategory
import com.example.data.model.Transaction
import com.example.data.model.TransactionStatus
import com.example.data.model.TransactionType
import com.example.ui.theme.*
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.abs

fun formatCurrency(amount: Double): String {
    val formatter = NumberFormat.getCurrencyInstance(Locale("en", "IN"))
    return formatter.format(amount).replace("INR", "₹").trim()
}

fun formatDateTime(timestamp: Long): String {
    val sdf = SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault())
    return sdf.format(Date(timestamp))
}

@Composable
fun AcademicSimulationBadge(
    modifier: Modifier = Modifier,
    onAboutClick: (() -> Unit)? = null
) {
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable(enabled = onAboutClick != null) { onAboutClick?.invoke() }
            .testTag("academic_simulation_badge"),
        color = AccentAmberLight,
        shape = RoundedCornerShape(16.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Color(0xFFFDE68A))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(24.dp)
                    .background(Color(0xFFFEF3C7), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Info,
                    contentDescription = "Simulation Notice",
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(16.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "ACADEMIC SIMULATION • TEST MODE",
                    fontSize = 11.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF92400E),
                    letterSpacing = 0.5.sp
                )
                Text(
                    text = "No real money or live NPCI transfers. For academic demonstration only.",
                    fontSize = 11.sp,
                    color = Color(0xFFB45309),
                    lineHeight = 14.sp
                )
            }
            if (onAboutClick != null) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Details",
                    tint = Color(0xFFD97706),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

/**
 * Geometric Balance Hero Card
 * Rich Indigo 600 with subtle circular geometry cutout accent and crisp typography
 */
@Composable
fun MockBankCard(
    bankName: String,
    accountNumber: String,
    balance: Double,
    upiId: String,
    isBalanceHidden: Boolean,
    onToggleBalance: () -> Unit,
    onAddFundsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .shadow(12.dp, RoundedCornerShape(32.dp), spotColor = Indigo600.copy(alpha = 0.35f))
            .testTag("mock_bank_card"),
        shape = RoundedCornerShape(32.dp),
        colors = CardDefaults.cardColors(containerColor = Indigo600)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.linearGradient(
                        colors = listOf(
                            Indigo600,
                            Color(0xFF4338CA),
                            Color(0xFF3730A3)
                        )
                    )
                )
                .padding(24.dp)
        ) {
            // Geometric Balance decorative circular cutout
            Box(
                modifier = Modifier
                    .size(130.dp)
                    .offset(x = 60.dp, y = (-50).dp)
                    .align(Alignment.TopEnd)
                    .background(Color.White.copy(alpha = 0.10f), CircleShape)
            )
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .offset(x = 20.dp, y = (-20).dp)
                    .align(Alignment.TopEnd)
                    .background(Color.White.copy(alpha = 0.06f), CircleShape)
            )

            Column(modifier = Modifier.fillMaxWidth()) {
                // Header row
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Top
                ) {
                    Column {
                        Text(
                            text = bankName,
                            color = Indigo100,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 0.2.sp
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "•••• $accountNumber",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 11.sp,
                            fontFamily = FontFamily.Monospace
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White.copy(alpha = 0.20f),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.25f))
                    ) {
                        Text(
                            text = "UPI ID: $upiId",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                Text(
                    text = "Available Balance",
                    color = Indigo100,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Medium
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isBalanceHidden) "₹ • • • • •" else formatCurrency(balance),
                        color = Color.White,
                        fontSize = 32.sp,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    )

                    IconButton(
                        onClick = onToggleBalance,
                        modifier = Modifier
                            .size(36.dp)
                            .background(Color.White.copy(alpha = 0.15f), CircleShape)
                            .testTag("toggle_balance_button")
                    ) {
                        Icon(
                            imageVector = if (isBalanceHidden) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                            contentDescription = if (isBalanceHidden) "Show Balance" else "Hide Balance",
                            tint = Color.White,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(22.dp))

                // Action buttons inside card
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Button(
                        onClick = onAddFundsClick,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp)
                            .testTag("add_funds_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.White,
                            contentColor = Indigo600
                        ),
                        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp)
                    ) {
                        Text(
                            text = "Add Money",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    OutlinedButton(
                        onClick = onToggleBalance,
                        modifier = Modifier
                            .weight(1f)
                            .height(42.dp),
                        shape = RoundedCornerShape(14.dp),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.5f)),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White)
                    ) {
                        Text(
                            text = if (isBalanceHidden) "Reveal" else "Hide State",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun getCategoryIcon(category: ExpenseCategory): ImageVector {
    return when (category) {
        ExpenseCategory.FOOD -> Icons.Default.Restaurant
        ExpenseCategory.SHOPPING -> Icons.Default.ShoppingBag
        ExpenseCategory.BILLS -> Icons.Default.ReceiptLong
        ExpenseCategory.TRAVEL -> Icons.Default.DirectionsCar
        ExpenseCategory.ENTERTAINMENT -> Icons.Default.Movie
        ExpenseCategory.EDUCATION -> Icons.Default.School
        ExpenseCategory.TRANSFER -> Icons.Default.SwapHoriz
        ExpenseCategory.RENT -> Icons.Default.Home
        ExpenseCategory.OTHER -> Icons.Default.Category
    }
}

@Composable
fun getCategoryColor(category: ExpenseCategory): Color {
    return when (category) {
        ExpenseCategory.FOOD -> Color(0xFFEA580C)
        ExpenseCategory.SHOPPING -> Color(0xFFDB2777)
        ExpenseCategory.BILLS -> Color(0xFF2563EB)
        ExpenseCategory.TRAVEL -> Color(0xFF0284C7)
        ExpenseCategory.ENTERTAINMENT -> Color(0xFF7C3AED)
        ExpenseCategory.EDUCATION -> AccentEmerald
        ExpenseCategory.TRANSFER -> Indigo600
        ExpenseCategory.RENT -> Color(0xFFDC2626)
        ExpenseCategory.OTHER -> Slate600
    }
}

@Composable
fun TransactionItemRow(
    transaction: Transaction,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val catColor = getCategoryColor(transaction.category)
    val isReceived = transaction.type == TransactionType.RECEIVED

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .testTag("transaction_item_${transaction.id}"),
        color = Color.White,
        shape = RoundedCornerShape(20.dp),
        border = androidx.compose.foundation.BorderStroke(1.dp, Slate100),
        shadowElevation = 1.dp
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(
                        if (isReceived) Color(0xFFECFDF5) else catColor.copy(alpha = 0.10f),
                        RoundedCornerShape(14.dp)
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isReceived) Icons.Default.ArrowDownward else getCategoryIcon(transaction.category),
                    contentDescription = transaction.category.displayName,
                    tint = if (isReceived) AccentEmerald else catColor,
                    modifier = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = transaction.counterparty,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = Slate900
                )
                Spacer(modifier = Modifier.height(2.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = transaction.category.displayName,
                        fontSize = 11.sp,
                        color = Slate400
                    )
                    Text(
                        text = " • ",
                        fontSize = 11.sp,
                        color = Slate400
                    )
                    Text(
                        text = formatDateTime(transaction.timestamp),
                        fontSize = 11.sp,
                        color = Slate400
                    )
                }
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                val isSuccess = transaction.status == TransactionStatus.SUCCESS
                val amountPrefix = if (isReceived) "+ " else "- "
                val amountColor = when {
                    !isSuccess -> AccentRed
                    isReceived -> AccentEmerald
                    else -> Slate900
                }

                Text(
                    text = "$amountPrefix${formatCurrency(transaction.amount)}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp,
                    color = amountColor
                )

                Spacer(modifier = Modifier.height(2.dp))

                if (!isSuccess) {
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = AccentRedLight
                    ) {
                        Text(
                            text = "FAILED",
                            color = AccentRed,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                        )
                    }
                } else {
                    Text(
                        text = transaction.paymentMode,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Medium,
                        color = Slate400
                    )
                }
            }
        }
    }
}

@Composable
fun QrMatrixCanvas(
    payload: String,
    modifier: Modifier = Modifier,
    sizeDp: Dp = 200.dp,
    tintColor: Color = Indigo600
) {
    val matrixSize = 25
    val hash = abs(payload.hashCode())

    Surface(
        modifier = modifier.size(sizeDp),
        shape = RoundedCornerShape(24.dp),
        color = Color.White,
        border = androidx.compose.foundation.BorderStroke(2.dp, Slate100),
        shadowElevation = 3.dp
    ) {
        Canvas(modifier = Modifier
            .fillMaxSize()
            .padding(18.dp)) {
            val blockSize = size.width / matrixSize

            fun drawFinder(startX: Int, startY: Int) {
                for (r in 0 until 7) {
                    for (c in 0 until 7) {
                        val isBorder = r == 0 || r == 6 || c == 0 || c == 6
                        val isCenter = r in 2..4 && c in 2..4
                        if (isBorder || isCenter) {
                            drawRect(
                                color = tintColor,
                                topLeft = Offset((startX + c) * blockSize, (startY + r) * blockSize),
                                size = Size(blockSize, blockSize)
                            )
                        }
                    }
                }
            }

            drawFinder(0, 0)
            drawFinder(matrixSize - 7, 0)
            drawFinder(0, matrixSize - 7)

            for (r in 0 until matrixSize) {
                for (c in 0 until matrixSize) {
                    val inTopLeft = r < 8 && c < 8
                    val inTopRight = r < 8 && c >= matrixSize - 8
                    val inBottomLeft = r >= matrixSize - 8 && c < 8

                    if (!inTopLeft && !inTopRight && !inBottomLeft) {
                        val seed = (r * 31 + c * 17 + hash)
                        val isFilled = (seed % 3 == 0) || (seed % 7 == 0)
                        if (isFilled) {
                            drawRect(
                                color = tintColor,
                                topLeft = Offset(c * blockSize, r * blockSize),
                                size = Size(blockSize, blockSize)
                            )
                        }
                    }
                }
            }
        }
    }
}
