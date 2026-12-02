package com.viznu.destiny.feature.wallet

import android.content.Intent
import android.content.res.Configuration
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Payment
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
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
import com.viznu.destiny.domain.usecase.MemberFinancialSummary
import com.viznu.destiny.domain.usecase.SimplifiedTransaction
import com.viznu.destiny.domain.usecase.SimplifyDebtsUseCase
import com.viznu.destiny.ui.components.DestinyBackButton
import com.viznu.destiny.ui.components.DestinyEmptyState
import com.viznu.destiny.ui.components.DestinyPrimaryButton
import com.viznu.destiny.ui.theme.DestinyTheme
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import java.time.LocalDateTime
import kotlin.math.abs

private enum class MemberDotStatus {
    CREDITOR,
    DEBTOR,
    SETTLED
}

private data class LiveMemberBalanceRow(
    val ledger: MemberFinancialSummary,
    val poolContribution: Double,
    val poolLeft: Double,
    val status: MemberDotStatus
)

/**
 * Live Color-Dot Balances & Debt Settlement Screen.
 * Shows each member's live spending, fair share, amount left, and debt status with
 * color-coded indicator dots (Green = spent extra / gets back, Red = in debt / owes,
 * Amber = settled), followed by simplified one-tap UPI settlement transfers.
 */
@Composable
fun SettlementScreen(
    members: Map<String, String>,
    expenses: List<Expense>,
    wallet: Wallet? = null,
    participants: List<TripParticipant> = emptyList(),
    currentUserId: String = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user",
    onBackClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = DestinyThemeTokens.extendedColors
    val greenColor = ext.settledGreen
    val redColor = ext.owedRed
    val amberColor = ext.ratingAmber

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

    val simplifyUseCase = remember { SimplifyDebtsUseCase() }
    val transactions: List<SimplifiedTransaction> = remember(mergedMembers, expenses, wallet?.currency) {
        simplifyUseCase(mergedMembers, expenses, wallet?.currency ?: "INR")
    }
    val memberRows: List<LiveMemberBalanceRow> = remember(mergedMembers, expenses, participants) {
        val rawLedgers = simplifyUseCase.calculateMemberLedgers(mergedMembers, expenses)
        val contribByUser = participants.associate { it.userId to it.personalInvestment }
        rawLedgers.map { ledger ->
            val poolContribution = contribByUser[ledger.userId] ?: 0.0
            val status = when {
                ledger.netBalance > 0.5 -> MemberDotStatus.CREDITOR
                ledger.netBalance < -0.5 -> MemberDotStatus.DEBTOR
                else -> MemberDotStatus.SETTLED
            }
            val poolLeft = if (poolContribution > 0.0) {
                poolContribution - ledger.totalShare
            } else {
                ledger.netBalance
            }
            LiveMemberBalanceRow(
                ledger = ledger,
                poolContribution = poolContribution,
                poolLeft = poolLeft,
                status = status
            )
        }.sortedWith(
            compareBy<LiveMemberBalanceRow> {
                when (it.status) {
                    MemberDotStatus.DEBTOR -> 0
                    MemberDotStatus.CREDITOR -> 1
                    MemberDotStatus.SETTLED -> 2
                }
            }.thenByDescending { abs(it.ledger.netBalance) }
        )
    }

    val creditorCount = remember(memberRows) { memberRows.count { it.status == MemberDotStatus.CREDITOR } }
    val debtorCount = remember(memberRows) { memberRows.count { it.status == MemberDotStatus.DEBTOR } }
    val settledCount = remember(memberRows) { memberRows.count { it.status == MemberDotStatus.SETTLED } }

    val totalPool = wallet?.totalContributed ?: memberRows.sumOf { it.poolContribution }
    val totalSpent = remember(expenses) { expenses.sumOf { it.amount } }
    val poolBalance = wallet?.remainingBalance ?: (totalPool - totalSpent)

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
                            text = "Balances & Debt",
                            style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Live color-dot view of spent, left & debt",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            }
        }
    ) { innerPadding ->
        if (memberRows.isEmpty() && expenses.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(16.dp),
                contentAlignment = Alignment.Center
            ) {
                DestinyEmptyState(
                    title = "No member balances yet",
                    description = "Add Cash In or Cash Out entries in Shared Expenses to see live per-person left and debt status.",
                    buttonText = "Back to Ledger",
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
                // Live Group Totals Summary Card
                item(key = "group_totals") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerLow,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            SummaryMetricColumn(
                                label = "Total Cash In",
                                value = "₹${formatIndianRupeeAmount(totalPool)}",
                                valueColor = greenColor,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalThinDivider()
                            SummaryMetricColumn(
                                label = "Total Spent",
                                value = "₹${formatIndianRupeeAmount(totalSpent)}",
                                valueColor = redColor,
                                modifier = Modifier.weight(1f)
                            )
                            VerticalThinDivider()
                            SummaryMetricColumn(
                                label = "Pool Left",
                                value = "₹${formatIndianRupeeAmount(poolBalance)}",
                                valueColor = if (poolBalance >= 0.0) greenColor else redColor,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }

                // Live Color-Dot Legend Strip
                item(key = "color_legend") {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Live Status Dots",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                ColorDotLegendPill(
                                    dotColor = greenColor,
                                    label = "Spent+ ($creditorCount)",
                                    modifier = Modifier.weight(1f)
                                )
                                ColorDotLegendPill(
                                    dotColor = redColor,
                                    label = "In Debt ($debtorCount)",
                                    modifier = Modifier.weight(1f)
                                )
                                ColorDotLegendPill(
                                    dotColor = amberColor,
                                    label = "Settled ($settledCount)",
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Per-Person Live Cards
                item(key = "members_header") {
                    Text(
                        text = "Each Member (${memberRows.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }

                items(memberRows, key = { "member_${it.ledger.userId}" }) { row ->
                    MemberBalanceDotCard(
                        row = row,
                        isCurrentUser = row.ledger.userId == currentUserId,
                        greenColor = greenColor,
                        redColor = redColor,
                        amberColor = amberColor
                    )
                }

                // Suggested Direct UPI Transfers
                item(key = "transfers_header") {
                    Text(
                        text = "Suggested Transfers (${transactions.size})",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                if (transactions.isEmpty()) {
                    item(key = "all_settled_banner") {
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
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = null,
                                    tint = greenColor
                                )
                                Column {
                                    Text(
                                        text = "All group expenses are settled",
                                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                        color = greenColor
                                    )
                                    Text(
                                        text = "No pending member-to-member transfers right now.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                } else {
                    items(transactions, key = { "${it.fromUserId}_${it.toUserId}" }) { tx ->
                        SuggestedTransferCard(
                            tx = tx,
                            isCurrentUserDebtor = tx.fromUserId == currentUserId,
                            isCurrentUserCreditor = tx.toUserId == currentUserId,
                            greenColor = greenColor,
                            redColor = redColor,
                            onPayViaUpi = {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(tx.upiIntentUri))
                                val chooser = Intent.createChooser(intent, "Pay ${tx.toUserName} via UPI")
                                runCatching { context.startActivity(chooser) }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SummaryMetricColumn(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun VerticalThinDivider() {
    Box(
        modifier = Modifier
            .width(1.dp)
            .height(28.dp)
            .background(MaterialTheme.colorScheme.outlineVariant)
    )
}

@Composable
private fun ColorDotLegendPill(
    dotColor: Color,
    label: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(999.dp),
        color = dotColor.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.28f)),
        modifier = modifier.defaultMinSize(minHeight = 32.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(dotColor)
            )
            Spacer(modifier = Modifier.width(5.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = dotColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun MemberBalanceDotCard(
    row: LiveMemberBalanceRow,
    isCurrentUser: Boolean,
    greenColor: Color,
    redColor: Color,
    amberColor: Color
) {
    val dotColor = when (row.status) {
        MemberDotStatus.CREDITOR -> greenColor
        MemberDotStatus.DEBTOR -> redColor
        MemberDotStatus.SETTLED -> amberColor
    }
    val statusBadgeText = when (row.status) {
        MemberDotStatus.CREDITOR -> "Gets +₹${formatIndianRupeeAmount(row.ledger.netBalance)}"
        MemberDotStatus.DEBTOR -> "In Debt ₹${formatIndianRupeeAmount(-row.ledger.netBalance)}"
        MemberDotStatus.SETTLED -> "Settled ₹0"
    }
    val statusSubtitle = when (row.status) {
        MemberDotStatus.CREDITOR -> "Paid extra for group • Others owe them"
        MemberDotStatus.DEBTOR -> "In debt • Needs to pay back"
        MemberDotStatus.SETTLED -> "Balanced • All settled up"
    }

    val a11ySummary = "${row.ledger.userName}, $statusBadgeText, spent ₹${formatIndianRupeeAmount(row.ledger.totalPaidOrContributed)}"

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, dotColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .semantics { contentDescription = a11ySummary }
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
                // Glowing Live Color Dot
                Box(
                    modifier = Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(dotColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .size(13.dp)
                            .clip(CircleShape)
                            .background(dotColor)
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (isCurrentUser) "${row.ledger.userName} (You)" else row.ledger.userName,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = statusSubtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = dotColor.copy(alpha = 0.14f)
                ) {
                    Text(
                        text = statusBadgeText,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = dotColor,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                MetricCell(
                    label = "Spent",
                    value = "₹${formatIndianRupeeAmount(row.ledger.totalPaidOrContributed)}",
                    valueColor = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.weight(1f)
                )
                MetricCell(
                    label = "Share",
                    value = "₹${formatIndianRupeeAmount(row.ledger.totalShare)}",
                    valueColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f)
                )
                MetricCell(
                    label = if (row.poolLeft >= -0.5) "Left" else "Short / Debt",
                    value = if (row.poolLeft >= 0.0) {
                        "₹${formatIndianRupeeAmount(row.poolLeft)}"
                    } else {
                        "-₹${formatIndianRupeeAmount(-row.poolLeft)}"
                    },
                    valueColor = when {
                        row.poolLeft > 0.5 -> greenColor
                        row.poolLeft < -0.5 -> redColor
                        else -> amberColor
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun MetricCell(
    label: String,
    value: String,
    valueColor: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1
        )
        Text(
            text = value,
            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
            color = valueColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun SuggestedTransferCard(
    tx: SimplifiedTransaction,
    isCurrentUserDebtor: Boolean,
    isCurrentUserCreditor: Boolean,
    greenColor: Color,
    redColor: Color,
    onPayViaUpi: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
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
                // Debtor red dot
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(redColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tx.fromUserName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = redColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f, fill = false)
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                    contentDescription = "pays",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier
                        .padding(horizontal = 6.dp)
                        .size(16.dp)
                )
                Box(
                    modifier = Modifier
                        .size(10.dp)
                        .clip(CircleShape)
                        .background(greenColor)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = tx.toUserName,
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                    color = greenColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "₹${formatIndianRupeeAmount(tx.amount)}",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }

            if (isCurrentUserDebtor) {
                DestinyPrimaryButton(
                    text = "Pay ₹${formatIndianRupeeAmount(tx.amount)} via UPI",
                    leadingIcon = Icons.Default.Payment,
                    onClick = onPayViaUpi
                )
            } else if (isCurrentUserCreditor) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = greenColor.copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, greenColor.copy(alpha = 0.30f)),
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
                            imageVector = Icons.Default.CheckCircle,
                            contentDescription = null,
                            tint = greenColor,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Money credited to your account (+₹${formatIndianRupeeAmount(tx.amount)}) • From ${tx.fromUserName}",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                            color = greenColor
                        )
                    }
                }
            } else {
                Text(
                    text = "Pending transfer: ${tx.fromUserName} owes ${tx.toUserName} ₹${formatIndianRupeeAmount(tx.amount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Preview(showBackground = true, uiMode = Configuration.UI_MODE_NIGHT_YES)
@Composable
private fun SettlementScreenPreview() {
    DestinyTheme {
        SettlementScreen(
            members = mapOf("u1" to "Vishnu", "u2" to "Arjun", "u3" to "Meera"),
            expenses = listOf(
                Expense(
                    id = "e1",
                    tripId = "t1",
                    title = "Hotel Stay",
                    amount = 6000.0,
                    category = ExpenseCategory.HOTEL,
                    paidById = "u1",
                    paidByName = "Vishnu",
                    date = LocalDateTime.now(),
                    splitMode = SplitMode.EQUAL,
                    participantIds = listOf("u1", "u2", "u3"),
                    shares = mapOf("u1" to 2000.0, "u2" to 2000.0, "u3" to 2000.0),
                    contributions = mapOf("u1" to 6000.0)
                )
            ),
            wallet = Wallet(
                tripId = "t1",
                totalContributed = 10000.0,
                totalSpent = 6000.0
            ),
            currentUserId = "u1",
            onBackClick = {}
        )
    }
}
