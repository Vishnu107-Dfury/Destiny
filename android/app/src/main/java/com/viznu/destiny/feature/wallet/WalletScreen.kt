package com.viznu.destiny.feature.wallet

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.ParticipantRole
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.domain.usecase.SimplifyDebtsUseCase
import com.viznu.destiny.ui.components.DestinyCard
import com.viznu.destiny.ui.components.DestinyEmptyState
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.components.DestinyTopAppBar
import com.viznu.destiny.ui.components.ExpenseLedgerRow
import com.viznu.destiny.ui.components.ExpenseLedgerType
import com.viznu.destiny.ui.components.FinzoMascot
import com.viznu.destiny.ui.components.FinzoMood
import com.viznu.destiny.ui.theme.DestinyThemeTokens

/**
 * Shared Expenses & Group Wallet Ledger Screen.
 * Displays everyone who joined by name along with their paid amounts, split share, net balance,
 * individual expense items, and settlement breakdown.
 */
@Composable
fun WalletScreen(
    wallet: Wallet?,
    members: Map<String, String>, // userId -> name
    participants: List<TripParticipant> = emptyList(),
    expenses: List<Expense> = emptyList(),
    currentUserId: String = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user",
    onBackClick: () -> Unit,
    onAddContribution: (String, Double) -> Unit,
    onViewSettlementsClick: () -> Unit,
    onPlanTripClick: () -> Unit = onBackClick,
    modifier: Modifier = Modifier
) {
    var showAddDialog by remember { mutableStateOf(false) }
    var contributionAmount by remember { mutableStateOf("") }

    // Merge all joined participants, member map, and expense payer names so everyone who joined appears by name
    val mergedMembers = remember(members, participants, expenses) {
        linkedMapOf<String, String>().apply {
            participants
                .filter { !it.isBlocked && it.joinStatus == JoinStatus.APPROVED }
                .forEach { p -> if (p.displayName.isNotBlank()) put(p.userId, p.displayName) }
            members.forEach { (uid, name) -> if (name.isNotBlank()) putIfAbsent(uid, name) }
            expenses.forEach { exp ->
                if (exp.paidById.isNotBlank() && exp.paidByName.isNotBlank()) {
                    putIfAbsent(exp.paidById, exp.paidByName)
                }
            }
        }
    }
    var selectedMemberId by remember(mergedMembers) { mutableStateOf(mergedMembers.keys.firstOrNull() ?: "") }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Transparent,
        topBar = {
            DestinyTopAppBar(
                title = "Shared Expenses",
                onBackClick = onBackClick
            )
        },
        floatingActionButton = {
            if (wallet != null) {
                FloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Contribution")
                }
            }
        }
    ) { innerPadding ->
        if (wallet == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(20.dp),
                contentAlignment = Alignment.Center
            ) {
                DestinyEmptyState(
                    title = "No Active Shared Trip",
                    description = "Plan or join a Group Trip to view shared expenses and member balances by name.",
                    buttonText = "Plan or Join Trip",
                    onButtonClick = onPlanTripClick
                )
            }
            return@Scaffold
        }

        val ext = DestinyThemeTokens.extendedColors
        val debtsUseCase = remember { SimplifyDebtsUseCase() }
        val ledgers = remember(mergedMembers, expenses) { debtsUseCase.calculateMemberLedgers(mergedMembers, expenses) }
        val settlements = remember(mergedMembers, expenses) { debtsUseCase(mergedMembers, expenses, wallet.currency) }
        val myLedger = ledgers.find { it.userId == currentUserId }
        val myPersonalPaid = myLedger?.totalPaidOrContributed ?: 0.0
        val myOwesList = settlements.filter { it.fromUserId == currentUserId }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(12.dp))

            // Block 1: Hero Kitty Balance Card
            DestinyCard(
                backgroundColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.5f)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SHARED EXPENSES • ${mergedMembers.size.coerceAtLeast(1)} MEMBERS",
                            style = MaterialTheme.typography.labelMedium.copy(
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.8.sp
                            ),
                            color = MaterialTheme.colorScheme.primary
                        )
                        FinzoMascot(
                            size = 36.dp,
                            mood = if (wallet.remainingBalance > 5000) FinzoMood.CELEBRATING else FinzoMood.NORMAL
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = "${wallet.currency} ${wallet.remainingBalance.toInt()} left",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 30.sp
                        ),
                        color = MaterialTheme.colorScheme.onBackground
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    LinearProgressIndicator(
                        progress = { (wallet.spendPercentage / 100f).coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp)),
                        color = MaterialTheme.colorScheme.primary,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Kitty / Budget",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${wallet.currency} ${wallet.totalContributed.toInt()}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onBackground
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Total Shared Spent",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "${wallet.currency} ${wallet.totalSpent.toInt()}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Block 2: Everyone Who Joined — Individual Shared Expense Breakdown
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Group,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "Joined Members Shared Expenses (${ledgers.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                ledgers.forEach { entry ->
                    val participantInfo = participants.find { it.userId == entry.userId }
                    val isAdmin = participantInfo?.role == ParticipantRole.ADMIN
                    val isMe = entry.userId == currentUserId
                    val roleBadge = buildString {
                        if (isMe) append("You")
                        if (isAdmin) {
                            if (isNotEmpty()) append(" • ")
                            append("Admin")
                        }
                    }
                    val memberPaidExpenses = expenses.filter {
                        it.paidById == entry.userId || (it.contributions[entry.userId] ?: 0.0) > 0.0
                    }

                    val balanceText = when {
                        entry.netBalance > 0.5 -> "+${wallet.currency} ${entry.netBalance.toInt()} gets back"
                        entry.netBalance < -0.5 -> "-${wallet.currency} ${kotlin.math.abs(entry.netBalance).toInt()} owes"
                        else -> "Settled"
                    }
                    val balanceColor = when {
                        entry.netBalance > 0.5 -> ext.settledGreen
                        entry.netBalance < -0.5 -> ext.owedRed
                        else -> MaterialTheme.colorScheme.onSurfaceVariant
                    }

                    DestinyCard {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(38.dp)
                                            .clip(CircleShape)
                                            .background(MaterialTheme.colorScheme.primary.copy(alpha = 0.16f)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = entry.userName.take(1).uppercase(),
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(
                                            text = entry.userName,
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (roleBadge.isNotBlank()) {
                                            Text(
                                                text = roleBadge,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = balanceColor.copy(alpha = 0.12f)
                                ) {
                                    Text(
                                        text = balanceText,
                                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                        color = balanceColor,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text(
                                        text = "Paid",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${wallet.currency} ${entry.totalPaidOrContributed.toInt()}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = "Total Share",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    Text(
                                        text = "${wallet.currency} ${entry.totalShare.toInt()}",
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }

                            if (memberPaidExpenses.isNotEmpty()) {
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    memberPaidExpenses.forEach { exp ->
                                        val paidAmt = if (exp.contributions.containsKey(entry.userId)) {
                                            exp.contributions[entry.userId] ?: 0.0
                                        } else {
                                            exp.amount
                                        }
                                        Text(
                                            text = "• ${exp.title} (${exp.category.displayName}): ${wallet.currency} ${paidAmt.toInt()}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                Text(
                                    text = "No expenses paid yet",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Block 3: Personal & Group Accounting Summary
            DestinyCard {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Personal & Group Settlement",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    ExpenseLedgerRow(
                        type = ExpenseLedgerType.PERSONAL,
                        label = "Your total paid",
                        amountText = "₹${myPersonalPaid.toInt()}"
                    )
                    if (myOwesList.isNotEmpty()) {
                        myOwesList.forEach { tx ->
                            ExpenseLedgerRow(
                                type = ExpenseLedgerType.OWED,
                                label = "You owe ${tx.toUserName}",
                                amountText = "-₹${tx.amount.toInt()}"
                            )
                        }
                    } else {
                        ExpenseLedgerRow(
                            type = ExpenseLedgerType.SETTLED,
                            label = "You're all settled!",
                            amountText = "₹0"
                        )
                    }
                    if (settlements.isNotEmpty()) {
                        settlements.forEach { tx ->
                            ExpenseLedgerRow(
                                type = ExpenseLedgerType.CONTRIBUTION,
                                label = "${tx.fromUserName} pays ${tx.toUserName}",
                                amountText = "₹${tx.amount.toInt()}"
                            )
                        }
                    }
                }
            }

            if (expenses.isNotEmpty()) {
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = "All Shared Expenses (${expenses.size})",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onBackground
                )
                Spacer(modifier = Modifier.height(10.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    expenses.forEach { exp ->
                        val splitWithNames = exp.participantIds
                            .mapNotNull { pid -> mergedMembers[pid] ?: if (pid == exp.paidById) exp.paidByName else null }
                            .distinct()
                            .joinToString(", ")
                        DestinyCard {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = exp.title,
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "Paid by ${mergedMembers[exp.paidById] ?: exp.paidByName} • ${exp.category.displayName}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                    if (splitWithNames.isNotBlank()) {
                                        Text(
                                            text = "Split among: $splitWithNames",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Text(
                                    text = "${wallet.currency} ${exp.amount.toInt()}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Block 4: Emergency & Reserve Funds
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                DestinyCard(modifier = Modifier.weight(1f)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.Shield,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.tertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Emergency Fund",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${wallet.currency} ${wallet.emergencyFund.toInt()}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }

                DestinyCard(modifier = Modifier.weight(1f)) {
                    Column {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                imageVector = Icons.Default.AccountBalanceWallet,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.secondary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Reserve Fund",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "${wallet.currency} ${wallet.reserveFund.toInt()}",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            DestinyPrimaryButton(
                text = "View Settlements & Balances",
                onClick = onViewSettlementsClick
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }

    if (showAddDialog && wallet != null) {
        AlertDialog(
            onDismissRequest = { showAddDialog = false },
            title = {
                Text(text = "Add Kitty Contribution", fontWeight = FontWeight.Bold)
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(
                        text = "Record money contributed into the group wallet by a member.",
                        style = MaterialTheme.typography.bodySmall
                    )
                    OutlinedTextField(
                        value = contributionAmount,
                        onValueChange = { contributionAmount = it },
                        label = { Text("Amount (${wallet.currency})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val amount = contributionAmount.toDoubleOrNull() ?: 0.0
                        if (amount > 0) {
                            onAddContribution(selectedMemberId, amount)
                            showAddDialog = false
                            contributionAmount = ""
                        }
                    }
                ) {
                    Text("Add", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showAddDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}
