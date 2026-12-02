package com.viznu.destiny.feature.wallet

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.ExpenseCategory
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.SplitMode
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.domain.usecase.SimplifiedTransaction
import com.viznu.destiny.domain.usecase.SimplifyDebtsUseCase
import com.viznu.destiny.ui.components.DestinyBackButton
import com.viznu.destiny.ui.components.DestinyEmptyState
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter

private enum class MyHistoryFilter(val label: String) {
    ALL("All"),
    INVESTED("Invested"),
    GROUP("Group Share"),
    OWN("Own Expense")
}

private data class PrivateHistoryRow(
    val id: String,
    val filter: MyHistoryFilter,
    val title: String,
    val subtitle: String,
    val badgeText: String,
    val amountText: String,
    val isPositive: Boolean,
    val isWhiteBadge: Boolean = false,
    val dateTime: LocalDateTime
)

/**
 * Private Personal Wallet ("My Wallet") Screen.
 * Strictly scoped to [currentUserId] — only shows the logged-in user's own
 * invested money, personal/own expenses, shared trip expense share, remaining balance,
 * debt/receivables with other members, and personal transaction history.
 */
@Composable
fun MyWalletScreen(
    wallet: Wallet?,
    members: Map<String, String>,
    participants: List<TripParticipant> = emptyList(),
    expenses: List<Expense> = emptyList(),
    currentUserId: String = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user",
    onBackClick: () -> Unit,
    onOpenSharedExpensesClick: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = DestinyThemeTokens.extendedColors
    val greenColor = ext.settledGreen
    val redColor = ext.owedRed
    val tripId = wallet?.tripId.orEmpty()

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

    val currentUserName = mergedMembers[currentUserId]
        ?: com.viznu.destiny.data.auth.AuthService.currentUser?.displayName?.takeIf { it.isNotBlank() }
        ?: "You"

    val myParticipant = remember(participants, currentUserId) {
        participants.find { it.userId == currentUserId }
    }

    // Strictly load CashIn entries only for the logged-in user
    val myCashInEntries = remember(tripId, currentUserId) {
        if (tripId.isBlank()) emptyList()
        else CashInLedgerStore.load(context, tripId).filter { it.memberId == currentUserId }
    }

    val myInvested = remember(myParticipant, myCashInEntries) {
        val cashInSum = myCashInEntries.sumOf { it.amount }
        maxOf(myParticipant?.personalInvestment ?: 0.0, cashInSum)
    }

    // Separate user's Own (Personal) expenses vs Shared Group expenses
    val myOwnExpenseList = remember(expenses, currentUserId) {
        expenses.filter { exp ->
            exp.paidById == currentUserId &&
                exp.participantIds.size == 1 &&
                exp.participantIds.firstOrNull() == currentUserId
        }
    }
    val myGroupExpenses = remember(expenses, currentUserId) {
        expenses.filter { exp ->
            val isOwnOnly = exp.participantIds.size == 1 && exp.participantIds.firstOrNull() == exp.paidById
            !isOwnOnly && (exp.paidById == currentUserId || exp.participantIds.contains(currentUserId) || exp.shares.containsKey(currentUserId))
        }
    }

    val myOwnTotal = remember(myOwnExpenseList) { myOwnExpenseList.sumOf { it.amount } }

    val simplifyUseCase = remember { SimplifyDebtsUseCase() }
    val allTransactions: List<SimplifiedTransaction> = remember(mergedMembers, expenses, wallet?.currency) {
        simplifyUseCase(mergedMembers, expenses, wallet?.currency ?: "INR")
    }
    // Only transfers involving the current user (what they owe or what others owe them)
    val myDebtsToOthers = remember(allTransactions, currentUserId) {
        allTransactions.filter { it.fromUserId == currentUserId }
    }
    val othersOweMe = remember(allTransactions, currentUserId) {
        allTransactions.filter { it.toUserId == currentUserId }
    }

    val myGroupShareTotal = remember(myGroupExpenses, currentUserId) {
        myGroupExpenses.sumOf { exp ->
            exp.shares[currentUserId]
                ?: if (exp.participantIds.contains(currentUserId) && exp.participantIds.isNotEmpty()) {
                    exp.amount / exp.participantIds.size
                } else 0.0
        }
    }
    val myPaidGroupTotal = remember(myGroupExpenses, currentUserId) {
        myGroupExpenses.filter { it.paidById == currentUserId }.sumOf { it.amount }
    }

    val myTotalExpenses = myGroupShareTotal + myOwnTotal
    val myRemainingMoney = myInvested - myTotalExpenses

    var activeFilter by remember { mutableStateOf(MyHistoryFilter.ALL) }

    val historyRows = remember(
        myInvested,
        myCashInEntries,
        myParticipant,
        myOwnExpenseList,
        myGroupExpenses,
        currentUserId
    ) {
        val list = mutableListOf<PrivateHistoryRow>()
        val cashInSum = myCashInEntries.sumOf { it.amount }
        val extraInitial = (myInvested - cashInSum).coerceAtLeast(0.0)
        if (extraInitial > 0.5) {
            val initTime = myParticipant?.joinedAt?.takeIf { it > 0L }?.let {
                Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDateTime()
            } ?: LocalDateTime.now().minusMinutes(5)
            list.add(
                PrivateHistoryRow(
                    id = "my_init_invest",
                    filter = MyHistoryFilter.INVESTED,
                    title = "Initial Pool Investment",
                    subtitle = "Private to $currentUserName",
                    badgeText = "Invested",
                    amountText = "+₹${formatIndianRupeeAmount(extraInitial)}",
                    isPositive = true,
                    dateTime = initTime
                )
            )
        }
        myCashInEntries.forEach { entry ->
            val dt = Instant.ofEpochMilli(entry.timestampMillis)
                .atZone(ZoneId.systemDefault()).toLocalDateTime()
            list.add(
                PrivateHistoryRow(
                    id = "my_cin_${entry.id}",
                    filter = MyHistoryFilter.INVESTED,
                    title = entry.note.ifBlank { "Cash In Deposit" },
                    subtitle = "Added by You",
                    badgeText = "Invested",
                    amountText = "+₹${formatIndianRupeeAmount(entry.amount)}",
                    isPositive = true,
                    dateTime = dt
                )
            )
        }
        myOwnExpenseList.forEach { exp ->
            list.add(
                PrivateHistoryRow(
                    id = "my_own_${exp.id}",
                    filter = MyHistoryFilter.OWN,
                    title = "${exp.category.displayName} • ${exp.title}",
                    subtitle = "Personal spending (Only visible to you)",
                    badgeText = "Own Expense",
                    amountText = "-₹${formatIndianRupeeAmount(exp.amount)}",
                    isPositive = false,
                    isWhiteBadge = true,
                    dateTime = exp.date
                )
            )
        }
        myGroupExpenses.forEach { exp ->
            val myShare = exp.shares[currentUserId]
                ?: if (exp.participantIds.contains(currentUserId) && exp.participantIds.isNotEmpty()) {
                    exp.amount / exp.participantIds.size
                } else 0.0
            val paidNote = if (exp.paidById == currentUserId) {
                "You paid ₹${formatIndianRupeeAmount(exp.amount)} • Your share ₹${formatIndianRupeeAmount(myShare)}"
            } else {
                "Paid by ${exp.paidByName} • Your share ₹${formatIndianRupeeAmount(myShare)}"
            }
            list.add(
                PrivateHistoryRow(
                    id = "my_grp_${exp.id}",
                    filter = MyHistoryFilter.GROUP,
                    title = "${exp.category.displayName} • ${exp.title}",
                    subtitle = paidNote,
                    badgeText = "Group Share",
                    amountText = "-₹${formatIndianRupeeAmount(myShare)}",
                    isPositive = false,
                    dateTime = exp.date
                )
            )
        }
        list.sortedByDescending { it.dateTime }
    }

    val filteredHistory = remember(historyRows, activeFilter) {
        if (activeFilter == MyHistoryFilter.ALL) historyRows
        else historyRows.filter { it.filter == activeFilter }
    }

    val timeFmt = remember { DateTimeFormatter.ofPattern("dd MMM, hh:mm a") }

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    DestinyBackButton(onClick = onBackClick)
                    Spacer(modifier = Modifier.width(8.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "My Wallet",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "$currentUserName • Private to you only",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                        modifier = Modifier.semantics { contentDescription = "Private wallet view" }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Private",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    ) { innerPadding ->
        if (wallet == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                DestinyEmptyState(
                    title = "No active trip wallet",
                    description = "Create or join a trip to view your private investments, expenses, debt with others, and personal history.",
                    buttonText = "Back",
                    onButtonClick = onBackClick
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .navigationBarsPadding(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Privacy Notice Banner
                item(key = "privacy_notice") {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Lock,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Only your own wallet, expenses, debt & history appear here. Other members cannot view this.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }

                // Personal Totals 2x2 Dashboard
                item(key = "personal_totals") {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PersonalWalletStatCard(
                                label = "Money Invested",
                                value = "₹${formatIndianRupeeAmount(myInvested)}",
                                caption = "Your pool cash in",
                                accentColor = greenColor,
                                modifier = Modifier.weight(1f)
                            )
                            PersonalWalletStatCard(
                                label = if (myRemainingMoney >= 0.0) "Money Left" else "Over Spent",
                                value = if (myRemainingMoney >= 0.0) {
                                    "₹${formatIndianRupeeAmount(myRemainingMoney)}"
                                } else {
                                    "-₹${formatIndianRupeeAmount(-myRemainingMoney)}"
                                },
                                caption = "After your expenses",
                                accentColor = if (myRemainingMoney >= 0.0) greenColor else redColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            PersonalWalletStatCard(
                                label = "Group Share Spent",
                                value = "₹${formatIndianRupeeAmount(myGroupShareTotal)}",
                                caption = "Paid ₹${formatIndianRupeeAmount(myPaidGroupTotal)}",
                                accentColor = redColor,
                                modifier = Modifier.weight(1f)
                            )
                            PersonalWalletStatCard(
                                label = "Own Expenses",
                                value = "₹${formatIndianRupeeAmount(myOwnTotal)}",
                                caption = "${myOwnExpenseList.size} personal entries",
                                accentColor = Color.White,
                                useDarkSurface = true,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Shortcut to Shared Group Ledger
                item(key = "shared_shortcut") {
                    OutlinedButton(
                        onClick = onOpenSharedExpensesClick,
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .defaultMinSize(minHeight = 48.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.AccountBalanceWallet,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Open Shared Expenses Ledger",
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold)
                        )
                    }
                }

                // Debt Amount For Other Persons (Strictly current user's debts / receivables)
                item(key = "debt_header") {
                    Text(
                        text = "My Debt & Balances With Others",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                if (myDebtsToOthers.isEmpty() && othersOweMe.isEmpty()) {
                    item(key = "no_personal_debt") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = greenColor.copy(alpha = 0.08f),
                            border = BorderStroke(1.dp, greenColor.copy(alpha = 0.30f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = greenColor
                                )
                                Text(
                                    text = "No pending debt with anyone right now.",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = greenColor
                                )
                            }
                        }
                    }
                } else {
                    items(myDebtsToOthers, key = { "owe_${it.toUserId}" }) { tx ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, redColor.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(12.dp)
                                            .clip(CircleShape)
                                            .background(redColor)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = "You owe ${tx.toUserName}",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = redColor,
                                        modifier = Modifier.weight(1f)
                                    )
                                    Text(
                                        text = "₹${formatIndianRupeeAmount(tx.amount)}",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = redColor
                                    )
                                }
                                DestinyPrimaryButton(
                                    text = "Pay ₹${formatIndianRupeeAmount(tx.amount)} via UPI",
                                    leadingIcon = Icons.Default.Payment,
                                    onClick = {
                                        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tx.upiIntentUri))
                                        val chooser = Intent.createChooser(intent, "Pay ${tx.toUserName} via UPI")
                                        runCatching { context.startActivity(chooser) }
                                    }
                                )
                            }
                        }
                    }

                    items(othersOweMe, key = { "owed_${it.fromUserId}" }) { tx ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, greenColor.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(12.dp)
                                        .clip(CircleShape)
                                        .background(greenColor)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${tx.fromUserName} owes you",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                        color = greenColor
                                    )
                                    Text(
                                        text = "Money to be credited to your account",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = "+₹${formatIndianRupeeAmount(tx.amount)}",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = greenColor
                                )
                            }
                        }
                    }
                }

                // Own History Filter Row + Items
                item(key = "history_header") {
                    Column(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.padding(top = 6.dp)
                    ) {
                        Text(
                            text = "My Own History (${filteredHistory.size})",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            MyHistoryFilter.entries.forEach { filterOption ->
                                FilterChip(
                                    selected = activeFilter == filterOption,
                                    onClick = { activeFilter = filterOption },
                                    label = { Text(filterOption.label) }
                                )
                            }
                        }
                    }
                }

                if (filteredHistory.isEmpty()) {
                    item(key = "empty_history") {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainerLow,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = "No personal wallet history entries for this filter yet.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(filteredHistory, key = { it.id }) { row ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surface,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(999.dp),
                                            color = if (row.isWhiteBadge) {
                                                Color.White
                                            } else if (row.isPositive) {
                                                greenColor.copy(alpha = 0.14f)
                                            } else {
                                                redColor.copy(alpha = 0.14f)
                                            }
                                        ) {
                                            Text(
                                                text = row.badgeText,
                                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                                color = if (row.isWhiteBadge) {
                                                    Color(0xFF111827)
                                                } else if (row.isPositive) {
                                                    greenColor
                                                } else {
                                                    redColor
                                                },
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = row.dateTime.format(timeFmt),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = row.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = row.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text = row.amountText,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = if (row.isPositive) greenColor else redColor
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PersonalWalletStatCard(
    label: String,
    value: String,
    caption: String,
    accentColor: Color,
    useDarkSurface: Boolean = false,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (useDarkSurface) MaterialTheme.colorScheme.surfaceContainerHigh else MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = accentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = caption,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun MyWalletScreenPreview() {
    DestinyTheme {
        MyWalletScreen(
            wallet = Wallet(tripId = "t1", totalContributed = 2500.0, totalSpent = 1100.0),
            members = mapOf("u1" to "Vishnu", "u2" to "Sal"),
            expenses = listOf(
                Expense(
                    id = "e1",
                    tripId = "t1",
                    title = "Lunch",
                    amount = 600.0,
                    category = ExpenseCategory.FOOD,
                    paidById = "u1",
                    paidByName = "Vishnu",
                    date = LocalDateTime.now(),
                    splitMode = SplitMode.EQUAL,
                    participantIds = listOf("u1", "u2"),
                    shares = mapOf("u1" to 300.0, "u2" to 300.0)
                ),
                Expense(
                    id = "e2",
                    tripId = "t1",
                    title = "Coffee",
                    amount = 150.0,
                    category = ExpenseCategory.FOOD,
                    paidById = "u1",
                    paidByName = "Vishnu",
                    date = LocalDateTime.now(),
                    splitMode = SplitMode.EQUAL,
                    participantIds = listOf("u1"),
                    shares = mapOf("u1" to 150.0)
                )
            ),
            currentUserId = "u1",
            onBackClick = {}
        )
    }
}
