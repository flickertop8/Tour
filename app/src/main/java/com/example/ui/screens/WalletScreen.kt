package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.MoneyOff
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.example.data.model.UserProfile
import com.example.data.model.WalletTransaction
import com.example.ui.components.GlassCard
import com.example.ui.components.StatusBadge
import com.example.ui.theme.CyberBlue
import com.example.ui.theme.DarkBackground
import com.example.ui.theme.DarkSurface
import com.example.ui.theme.DarkSurfaceVariant
import com.example.ui.theme.GlassBorder
import com.example.ui.theme.GoldYellow
import com.example.ui.theme.NeonGreen
import com.example.ui.theme.NeonRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun WalletScreen(
    userProfile: UserProfile?,
    transactions: List<WalletTransaction>,
    onSubmitDeposit: (amount: Double, method: String, senderNum: String, trxId: String) -> Unit,
    onSubmitWithdrawal: (amount: Double, method: String, accountNum: String) -> Unit
) {
    var showDepositDialog by remember { mutableStateOf(false) }
    var showWithdrawDialog by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "💰 Esports Wallet",
            color = TextPrimary,
            fontSize = 22.sp,
            fontWeight = FontWeight.Black
        )

        Spacer(modifier = Modifier.height(12.dp))

        // Balance Overview Card
        BalanceCard(
            totalBalance = userProfile?.totalEarnings ?: 0.0,
            onDepositClick = { showDepositDialog = true },
            onWithdrawClick = { showWithdrawDialog = true }
        )

        Spacer(modifier = Modifier.height(20.dp))

        // Transaction History Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(imageVector = Icons.Default.History, contentDescription = null, tint = NeonGreen)
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Transaction History",
                    color = TextPrimary,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        if (transactions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(32.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("No wallet transactions yet.", color = TextSecondary, fontSize = 13.sp)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                items(transactions) { tx ->
                    TransactionItemRow(transaction = tx)
                }
            }
        }
    }

    if (showDepositDialog) {
        DepositDialog(
            onDismiss = { showDepositDialog = false },
            onSubmit = { amt, method, num, trx ->
                onSubmitDeposit(amt, method, num, trx)
                showDepositDialog = false
            }
        )
    }

    if (showWithdrawDialog) {
        WithdrawDialog(
            availableBalance = userProfile?.totalEarnings ?: 0.0,
            onDismiss = { showWithdrawDialog = false },
            onSubmit = { amt, method, acc ->
                onSubmitWithdrawal(amt, method, acc)
                showWithdrawDialog = false
            }
        )
    }
}

@Composable
fun BalanceCard(
    totalBalance: Double,
    onDepositClick: () -> Unit,
    onWithdrawClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .border(1.dp, GlassBorder, RoundedCornerShape(20.dp)),
        color = DarkSurface
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            DarkSurfaceVariant,
                            NeonGreen.copy(alpha = 0.1f)
                        )
                    )
                )
                .padding(20.dp)
        ) {
            Column {
                Text(text = "AVAILABLE BALANCE", color = TextSecondary, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "৳${totalBalance.toInt()}",
                    color = GoldYellow,
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Black
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onDepositClick,
                        colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("wallet_deposit_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Add, contentDescription = null, tint = DarkBackground)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Add Deposit", color = DarkBackground, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }

                    Button(
                        onClick = onWithdrawClick,
                        colors = ButtonDefaults.buttonColors(containerColor = DarkSurfaceVariant),
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("wallet_withdraw_btn")
                    ) {
                        Icon(imageVector = Icons.Default.Payments, contentDescription = null, tint = GoldYellow)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Withdraw", color = GoldYellow, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionItemRow(transaction: WalletTransaction) {
    val isPositive = transaction.amount > 0
    GlassCard(modifier = Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (isPositive) NeonGreen.copy(alpha = 0.15f) else NeonRed.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (isPositive) Icons.Default.ArrowDownward else Icons.Default.ArrowUpward,
                        contentDescription = null,
                        tint = if (isPositive) NeonGreen else NeonRed,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column {
                    Text(
                        text = transaction.title,
                        color = TextPrimary,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${transaction.paymentMethod} • ${transaction.timestamp}",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = "${if (isPositive) "+" else ""}৳${transaction.amount.toInt()}",
                    color = if (isPositive) NeonGreen else TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Black
                )
                StatusBadge(text = transaction.status, type = if (transaction.status == "COMPLETED") "FREE" else "UPCOMING")
            }
        }
    }
}

@Composable
fun DepositDialog(
    onDismiss: () -> Unit,
    onSubmit: (amount: Double, method: String, senderNumber: String, transactionId: String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("bKash") }
    var amountText by remember { mutableStateOf("200") }
    var senderNumber by remember { mutableStateOf("01711223344") }
    var transactionId by remember { mutableStateOf("TRX9988123") }

    val methods = listOf("bKash", "Nagad", "Rocket")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp)),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Add Money / Manual Deposit", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                Text("Select Payment Gateway", color = TextSecondary, fontSize = 12.sp)
                Spacer(modifier = Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    methods.forEach { method ->
                        val isSel = selectedMethod == method
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, if (isSel) NeonGreen else GlassBorder, RoundedCornerShape(10.dp))
                                .padding(vertical = 8.dp),
                            color = if (isSel) NeonGreen.copy(alpha = 0.2f) else DarkBackground
                        ) {
                            Text(
                                text = method,
                                color = if (isSel) NeonGreen else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Official Merchant Numbers
                GlassCard(modifier = Modifier.fillMaxWidth()) {
                    Column {
                        Text("Official Cash Out / Send Money Number:", color = GoldYellow, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("+8801700998877 ($selectedMethod Personal)", color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Deposit Amount (৳)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = senderNumber,
                    onValueChange = { senderNumber = it },
                    label = { Text("Sender Mobile Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_sender_num_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = transactionId,
                    onValueChange = { transactionId = it },
                    label = { Text("Transaction ID (TrxID)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("deposit_trx_id_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NeonGreen)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 100.0
                        onSubmit(amt, selectedMethod, senderNumber, transactionId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonGreen),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_deposit_req_btn")
                ) {
                    Text("SUBMIT DEPOSIT REQUEST", color = DarkBackground, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}

@Composable
fun WithdrawDialog(
    availableBalance: Double,
    onDismiss: () -> Unit,
    onSubmit: (amount: Double, method: String, accountNum: String) -> Unit
) {
    var selectedMethod by remember { mutableStateOf("bKash") }
    var amountText by remember { mutableStateOf("100") }
    var accountNum by remember { mutableStateOf("01700112233") }

    val methods = listOf("bKash", "Nagad", "Rocket")

    Dialog(onDismissRequest = onDismiss) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(20.dp))
                .border(1.dp, GlassBorder, RoundedCornerShape(20.dp)),
            color = DarkSurface
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Withdraw Earnings", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    IconButton(onClick = onDismiss) {
                        Icon(imageVector = Icons.Default.Close, contentDescription = "Close", tint = TextSecondary)
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                Text("Available: ৳${availableBalance.toInt()} • Min Withdrawal: ৳100", color = GoldYellow, fontSize = 12.sp)

                Spacer(modifier = Modifier.height(14.dp))

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    methods.forEach { method ->
                        val isSel = selectedMethod == method
                        Surface(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, if (isSel) GoldYellow else GlassBorder, RoundedCornerShape(10.dp))
                                .padding(vertical = 8.dp),
                            color = if (isSel) GoldYellow.copy(alpha = 0.2f) else DarkBackground
                        ) {
                            Text(
                                text = method,
                                color = if (isSel) GoldYellow else TextSecondary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("Withdraw Amount (৳)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_amount_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldYellow)
                )

                Spacer(modifier = Modifier.height(10.dp))

                OutlinedTextField(
                    value = accountNum,
                    onValueChange = { accountNum = it },
                    label = { Text("$selectedMethod Account Number") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("withdraw_account_input"),
                    colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GoldYellow)
                )

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick = {
                        val amt = amountText.toDoubleOrNull() ?: 100.0
                        onSubmit(amt, selectedMethod, accountNum)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = GoldYellow),
                    shape = RoundedCornerShape(10.dp),
                    modifier = Modifier.fillMaxWidth().height(48.dp).testTag("submit_withdraw_req_btn")
                ) {
                    Text("CONFIRM WITHDRAWAL", color = DarkBackground, fontWeight = FontWeight.Black)
                }
            }
        }
    }
}
