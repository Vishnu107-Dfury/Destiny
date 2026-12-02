package com.viznu.destiny.feature.wallet

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.imePadding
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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.ExpenseCategory
import com.viznu.destiny.domain.model.JoinStatus
import com.viznu.destiny.domain.model.ParticipantRole
import com.viznu.destiny.domain.model.SplitMode
import com.viznu.destiny.domain.model.TripParticipant
import com.viznu.destiny.domain.model.Wallet
import com.viznu.destiny.domain.usecase.CalculateSplitUseCase
import com.viznu.destiny.domain.usecase.SimplifyDebtsUseCase
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.ui.components.DestinyBackButton
import com.viznu.destiny.ui.components.DestinyEmptyState
import com.viznu.destiny.ui.theme.DestinyThemeTokens
import org.json.JSONArray
import org.json.JSONObject
import java.text.NumberFormat
import java.time.Instant
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import java.util.UUID

internal data class CashInEntry(
    val id: String,
    val tripId: String,
    val memberId: String,
    val memberName: String,
    val amount: Double,
    val note: String,
    val timestampMillis: Long
)

private data class CashBookDisplayRow(
    val id: String,
    val isCashIn: Boolean,
    val title: String,
    val subtitle: String,
    val memberId: String,
    val memberName: String,
    val amount: Double,
    val runningBalance: Double,
    val dateTime: LocalDateTime,
    val expenseId: String? = null
)

internal object CashInLedgerStore {
    private const val PREFS = "destiny_cashbook_in_prefs"

    fun load(context: Context, tripId: String): List<CashInEntry> {
        val raw = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("cash_in_$tripId", "[]") ?: "[]"
        return runCatching {
            val arr = JSONArray(raw)
            (0 until arr.length()).mapNotNull { idx ->
                val o = arr.optJSONObject(idx) ?: return@mapNotNull null
                val id = o.optString("id")
                if (id.isBlank()) return@mapNotNull null
                CashInEntry(
                    id = id,
                    tripId = o.optString("tripId", tripId),
                    memberId = o.optString("memberId"),
                    memberName = o.optString("memberName", "Member"),
                    amount = o.optDouble("amount", 0.0),
                    note = o.optString("note", "Cash In"),
                    timestampMillis = o.optLong("timestampMillis", System.currentTimeMillis())
                )
            }
        }.getOrDefault(emptyList())
    }

    fun add(context: Context, entry: CashInEntry): List<CashInEntry> {
        val updated = listOf(entry) + load(context, entry.tripId)
        val arr = JSONArray()
        updated.forEach { e ->
            arr.put(
                JSONObject()
                    .put("id", e.id)
                    .put("tripId", e.tripId)
                    .put("memberId", e.memberId)
                    .put("memberName", e.memberName)
                    .put("amount", e.amount)
                    .put("note", e.note)
                    .put("timestampMillis", e.timestampMillis)
            )
        }
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("cash_in_${entry.tripId}", arr.toString())
            .apply()
        return updated
    }
}

internal fun formatIndianRupeeAmount(amount: Double): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "IN"))
    formatter.maximumFractionDigits = 0
    return formatter.format(kotlin.math.round(amount).toLong())
}

/**
 * Shared Expenses Live CashBook Ledger Screen.
 * - Top bar features a live member selector dropdown (All Group or any specific person),
 *   search toggle, and a direct button to open the Live Color-Dot Member Balances & Debt screen.
 * - Chronological Date-grouped Cash In (green) / Cash Out (red) rows with live running Balance.
 * - Fixed bottom Cash In & Cash Out buttons allow instant in-page adding by the member or admin,
 *   above a live Total Cash In / Total Cash Out / Balance summary footer.
 */
@Composable
fun WalletScreen(
    wallet: Wallet?,
    members: Map<String, String>,
    participants: List<TripParticipant> = emptyList(),
    expenses: List<Expense> = emptyList(),
    currentUserId: String = com.viznu.destiny.data.auth.AuthService.currentUser?.uid ?: "local_user",
    tripOwnerId: String = "",
    onBackClick: () -> Unit,
    onAddContribution: (String, Double) -> Unit,
    onAddExpense: (Expense) -> Unit = {},
    onExpenseClick: (String) -> Unit = {},
    onViewSettlementsClick: () -> Unit,
    onPlanTripClick: () -> Unit = onBackClick,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val ext = DestinyThemeTokens.extendedColors
    val greenColor = ext.settledGreen
    val redColor = ext.owedRed
    val tripId = wallet?.tripId.orEmpty()

    val isAdmin = remember(tripOwnerId, currentUserId, participants) {
        tripOwnerId.isBlank() ||
            tripOwnerId == currentUserId ||
            participants.any { it.userId == currentUserId && it.role == ParticipantRole.ADMIN }
    }

    // Merge joined participants, members map, and expense payers so every person is selectable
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

    var selectedFilterId by remember { mutableStateOf<String?>(null) } // null = All Group
    var showMemberMenu by remember { mutableStateOf(false) }
    var showSearchBar by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }

    var showCashInDialog by remember { mutableStateOf(false) }
    var showCashOutDialog by remember { mutableStateOf(false) }

    val cashInHistory = remember(tripId) {
        mutableStateListOf<CashInEntry>().apply {
            if (tripId.isNotBlank()) addAll(CashInLedgerStore.load(context, tripId))
        }
    }

    val simplifyUseCase = remember { SimplifyDebtsUseCase() }
    val memberLedgers = remember(mergedMembers, expenses) {
        simplifyUseCase.calculateMemberLedgers(mergedMembers, expenses)
    }
    val creditorCount = remember(memberLedgers) { memberLedgers.count { it.netBalance > 0.5 } }
    val debtorCount = remember(memberLedgers) { memberLedgers.count { it.netBalance < -0.5 } }

    // Build unified chronological ledger (explicit Cash In + baseline initial pool + Cash Out expenses)
    val ledgerSummary = remember(
        wallet,
        expenses,
        cashInHistory.toList(),
        participants,
        mergedMembers,
        selectedFilterId,
        searchQuery
    ) {
        val rawRows = mutableListOf<CashBookDisplayRow>()

        val explicitCashInTotal = cashInHistory.sumOf { it.amount }
        val walletPoolTotal = wallet?.totalContributed ?: 0.0
        val poolRemainder = (walletPoolTotal - explicitCashInTotal).coerceAtLeast(0.0)
        val earliestActivityMillis = listOfNotNull(
            cashInHistory.minOfOrNull { it.timestampMillis },
            expenses.minOfOrNull { it.date.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli() }
        ).minOrNull() ?: System.currentTimeMillis()
        val baselineStartTime = Instant.ofEpochMilli(earliestActivityMillis - 60_000L)
            .atZone(ZoneId.systemDefault()).toLocalDateTime()

        // Add any initial/synced participant contributions not covered by local CashIn logs
        if (poolRemainder > 0.5) {
            val participantPledges = participants
                .filter { !it.isBlocked && it.joinStatus == JoinStatus.APPROVED && it.personalInvestment > 0.0 }
            val pledgeSum = participantPledges.sumOf { it.personalInvestment }
            if (pledgeSum > 0.5 && pledgeSum <= poolRemainder + 1.0) {
                participantPledges.forEach { p ->
                    val dt = p.joinedAt.takeIf { it > 0L }?.let {
                        Instant.ofEpochMilli(it).atZone(ZoneId.systemDefault()).toLocalDateTime()
                    } ?: baselineStartTime
                    rawRows.add(
                        CashBookDisplayRow(
                            id = "init_part_${p.userId}",
                            isCashIn = true,
                            title = "Trip Pool Contribution",
                            subtitle = "${p.displayName} • Initial budget",
                            memberId = p.userId,
                            memberName = p.displayName,
                            amount = p.personalInvestment,
                            runningBalance = 0.0,
                            dateTime = dt
                        )
                    )
                }
                val leftoverPool = (poolRemainder - pledgeSum).coerceAtLeast(0.0)
                if (leftoverPool > 0.5) {
                    rawRows.add(
                        CashBookDisplayRow(
                            id = "init_pool_extra",
                            isCashIn = true,
                            title = "Group Kitty Addition",
                            subtitle = "Shared trip budget",
                            memberId = currentUserId,
                            memberName = mergedMembers[currentUserId] ?: "Group",
                            amount = leftoverPool,
                            runningBalance = 0.0,
                            dateTime = baselineStartTime
                        )
                    )
                }
            } else {
                rawRows.add(
                    CashBookDisplayRow(
                        id = "init_pool_$tripId",
                        isCashIn = true,
                        title = "Trip Pool / Cash In",
                        subtitle = "Initial group kitty",
                        memberId = currentUserId,
                        memberName = mergedMembers[currentUserId] ?: "Group",
                        amount = poolRemainder,
                        runningBalance = 0.0,
                        dateTime = baselineStartTime
                    )
                )
            }
        }

        cashInHistory.forEach { entry ->
            val dt = Instant.ofEpochMilli(entry.timestampMillis)
                .atZone(ZoneId.systemDefault()).toLocalDateTime()
            rawRows.add(
                CashBookDisplayRow(
                    id = entry.id,
                    isCashIn = true,
                    title = entry.note.ifBlank { "Cash In" },
                    subtitle = "Added by ${entry.memberName}",
                    memberId = entry.memberId,
                    memberName = entry.memberName,
                    amount = entry.amount,
                    runningBalance = 0.0,
                    dateTime = dt
                )
            )
        }

        expenses.forEach { exp ->
            val isPrivateOwnExpense = exp.participantIds.size == 1 && exp.participantIds.firstOrNull() == exp.paidById
            if (isPrivateOwnExpense && exp.paidById != currentUserId) return@forEach
            val payerName = mergedMembers[exp.paidById] ?: exp.paidByName
            rawRows.add(
                CashBookDisplayRow(
                    id = exp.id,
                    isCashIn = false,
                    title = "${exp.category.displayName} • ${exp.title}",
                    subtitle = "Paid by $payerName",
                    memberId = exp.paidById,
                    memberName = payerName,
                    amount = exp.amount,
                    runningBalance = 0.0,
                    dateTime = exp.date,
                    expenseId = exp.id
                )
            )
        }

        // Apply selected person filter & search filter
        val scopedRows = rawRows.filter { row ->
            val matchesMember = selectedFilterId == null || row.memberId == selectedFilterId
            val matchesQuery = searchQuery.isBlank() ||
                row.title.contains(searchQuery, ignoreCase = true) ||
                row.memberName.contains(searchQuery, ignoreCase = true) ||
                row.subtitle.contains(searchQuery, ignoreCase = true)
            matchesMember && matchesQuery
        }.sortedBy { it.dateTime }

        var cumulative = 0.0
        var totalIn = 0.0
        var totalOut = 0.0
        val withRunning = scopedRows.map { row ->
            if (row.isCashIn) {
                cumulative += row.amount
                totalIn += row.amount
            } else {
                cumulative -= row.amount
                totalOut += row.amount
            }
            row.copy(runningBalance = cumulative)
        }

        // Reverse for newest-date-first CashBook display
        val groupedNewestFirst = withRunning
            .reversed()
            .groupBy { it.dateTime.toLocalDate() }
            .toSortedMap(compareByDescending { it })

        Triple(groupedNewestFirst, totalIn, totalOut to cumulative)
    }

    val groupedByDate = ledgerSummary.first
    val totalCashIn = ledgerSummary.second
    val totalCashOut = ledgerSummary.third.first
    val currentBalance = ledgerSummary.third.second

    val dateFormatter = remember { DateTimeFormatter.ofPattern("EEE, dd MMM yyyy", Locale.getDefault()) }
    val timeFormatter = remember { DateTimeFormatter.ofPattern("hh:mm a", Locale.getDefault()) }

    val selectedHeaderTitle = selectedFilterId?.let { mergedMembers[it] ?: "Member" } ?: "All Group Ledger"

    Scaffold(
        modifier = modifier
            .fillMaxSize()
            .imePadding(),
        containerColor = Color.Transparent,
        topBar = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surfaceContainerLow)
                    .statusBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        DestinyBackButton(onClick = onBackClick)
                        Spacer(modifier = Modifier.width(8.dp))

                        Box {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .clickable { showMemberMenu = true }
                                    .padding(horizontal = 8.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = selectedHeaderTitle,
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onBackground,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Icon(
                                    imageVector = Icons.Default.ArrowDropDown,
                                    contentDescription = "Select person ledger",
                                    tint = MaterialTheme.colorScheme.primary
                                )
                            }
                            DropdownMenu(
                                expanded = showMemberMenu,
                                onDismissRequest = { showMemberMenu = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text("All Group Ledger", fontWeight = FontWeight.SemiBold) },
                                    onClick = {
                                        selectedFilterId = null
                                        showMemberMenu = false
                                    }
                                )
                                mergedMembers.forEach { (uid, name) ->
                                    val label = if (uid == currentUserId) "$name (You)" else name
                                    DropdownMenuItem(
                                        text = { Text(label) },
                                        onClick = {
                                            selectedFilterId = uid
                                            showMemberMenu = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(
                            onClick = {
                                showSearchBar = !showSearchBar
                                if (!showSearchBar) searchQuery = ""
                            },
                            modifier = Modifier.size(44.dp)
                        ) {
                            Icon(
                                imageVector = if (showSearchBar) Icons.Default.Close else Icons.Default.Search,
                                contentDescription = "Search ledger",
                                tint = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (showSearchBar) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text("Search category, note, or member...") },
                        singleLine = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp)
                    )
                }

                // Live status strip -> Button to open Color-Dot Balances & Debt Page
                if (wallet != null) {
                    Surface(
                        onClick = onViewSettlementsClick,
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .defaultMinSize(minHeight = 46.dp)
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(greenColor))
                                Text(
                                    text = "$creditorCount Spent+",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = greenColor
                                )
                                Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(redColor))
                                Text(
                                    text = "$debtorCount In Debt",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = redColor
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "Balances & Debt",
                                    style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                                    contentDescription = "Open Balances & Debt",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }

                    // CashBook Table Column Headers: Date | Cash In | Cash Out
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(MaterialTheme.colorScheme.surface)
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Date",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1.45f)
                        )
                        Text(
                            text = "Cash In",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = greenColor,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(0.9f)
                        )
                        Text(
                            text = "Cash Out",
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = redColor,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                }
            }
        },
        bottomBar = {
            if (wallet != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surfaceContainerLow,
                    tonalElevation = 4.dp,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(top = 8.dp)
                    ) {
                        // CashBook-inspired Dual Action Buttons: Green Cash In & Red Cash Out
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Button(
                                onClick = { showCashInDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF16A34A),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(
                                    text = "Cash In",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                            Button(
                                onClick = { showCashOutDialog = true },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFFDC2626),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(10.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .defaultMinSize(minHeight = 48.dp)
                            ) {
                                Text(
                                    text = "Cash Out",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        // Sticky 3-Column Totals Bar: Total Cash In | Total Cash Out | Balance
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Total Cash In",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = greenColor
                                )
                                Text(
                                    text = "₹${formatIndianRupeeAmount(totalCashIn)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = greenColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Total Cash Out",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = redColor
                                )
                                Text(
                                    text = "₹${formatIndianRupeeAmount(totalCashOut)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = redColor
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(28.dp)
                                    .background(MaterialTheme.colorScheme.outlineVariant)
                            )
                            val balColor = if (currentBalance >= 0) greenColor else redColor
                            Column(
                                modifier = Modifier.weight(1f),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    text = "Balance",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                                Text(
                                    text = "₹${formatIndianRupeeAmount(currentBalance)}",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.ExtraBold),
                                    color = balColor
                                )
                            }
                        }
                    }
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
                    description = "Plan or join a Group Trip to track live Cash In, Cash Out, and member balances.",
                    buttonText = "Plan or Join Trip",
                    onButtonClick = onPlanTripClick
                )
            }
            return@Scaffold
        }

        if (groupedByDate.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                DestinyEmptyState(
                    title = "No Ledger Entries Yet",
                    description = "Tap Cash In to add money or Cash Out to record a shared expense by category.",
                    buttonText = "Add Cash Out Expense",
                    onButtonClick = { showCashOutDialog = true }
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentPadding = PaddingValues(bottom = 16.dp)
            ) {
                groupedByDate.forEach { (date: LocalDate, rows: List<CashBookDisplayRow>) ->
                    item(key = "date_hdr_$date") {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                                .padding(horizontal = 16.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = date.format(dateFormatter),
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    items(rows, key = { it.id }) { row ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(enabled = row.expenseId != null) {
                                    row.expenseId?.let { onExpenseClick(it) }
                                }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1.45f)) {
                                    Text(
                                        text = row.title,
                                        style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                        color = MaterialTheme.colorScheme.onBackground,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${row.dateTime.format(timeFormatter)} • ${row.subtitle}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }

                                Text(
                                    text = if (row.isCashIn) formatIndianRupeeAmount(row.amount) else "",
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = greenColor,
                                    textAlign = TextAlign.End,
                                    modifier = Modifier.weight(0.9f)
                                )

                                Column(
                                    modifier = Modifier.weight(1f),
                                    horizontalAlignment = Alignment.End
                                ) {
                                    if (!row.isCashIn) {
                                        Text(
                                            text = formatIndianRupeeAmount(row.amount),
                                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                            color = redColor
                                        )
                                    }
                                    Text(
                                        text = "Balance ₹${formatIndianRupeeAmount(row.runningBalance)}",
                                        style = MaterialTheme.typography.labelSmall.copy(fontSize = 11.sp),
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.5f))
                    }
                }
            }
        }
    }

    // In-page Cash In Dialog (add money to pool for yourself)
    if (showCashInDialog && wallet != null) {
        val chosenMemberId = currentUserId
        val chosenMemberName = mergedMembers[chosenMemberId] ?: "You"
        var cashInAmount by remember { mutableStateOf("") }
        var cashInNote by remember { mutableStateOf("") }
        var cashInError by remember { mutableStateOf<String?>(null) }

        AlertDialog(
            onDismissRequest = { showCashInDialog = false },
            title = { Text("Cash In (Add Funds)", fontWeight = FontWeight.Bold, color = greenColor) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Added by: $chosenMemberName (You)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    OutlinedTextField(
                        value = cashInAmount,
                        onValueChange = {
                            cashInAmount = InputValidator.sanitizeDecimalInput(it)
                            cashInError = null
                        },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = cashInNote,
                        onValueChange = { cashInNote = it },
                        label = { Text("Note / Source (Optional)") },
                        placeholder = { Text("e.g. Trip pool deposit, UPI cash in") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (cashInError != null) {
                        Text(cashInError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val res = InputValidator.validateAmount(cashInAmount)
                        if (!res.isValid) {
                            cashInError = res.errorMessage
                            return@Button
                        }
                        val amt = cashInAmount.toDoubleOrNull() ?: return@Button
                        val memberName = mergedMembers[chosenMemberId] ?: "Traveler"
                        val entry = CashInEntry(
                            id = "cin_${UUID.randomUUID().toString().take(8)}",
                            tripId = tripId,
                            memberId = chosenMemberId,
                            memberName = memberName,
                            amount = amt,
                            note = cashInNote.trim().ifBlank { "Cash In Pool" },
                            timestampMillis = System.currentTimeMillis()
                        )
                        val updatedList = CashInLedgerStore.add(context, entry)
                        cashInHistory.clear()
                        cashInHistory.addAll(updatedList)
                        onAddContribution(chosenMemberId, amt)
                        showCashInDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text("Save Cash In", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCashInDialog = false }) { Text("Cancel") }
            }
        )
    }

    // In-page Cash Out Dialog (Add Expense right inside Shared Expenses)
    if (showCashOutDialog && wallet != null) {
        val paidById = currentUserId
        val paidByName = mergedMembers[paidById] ?: "You"
        var selectedCategory by remember { mutableStateOf(ExpenseCategory.FOOD) }
        var titleInput by remember { mutableStateOf("") }
        var amountInput by remember { mutableStateOf("") }
        var isOwnExpense by remember { mutableStateOf(false) }
        var splitWithIds by remember(mergedMembers) { mutableStateOf(mergedMembers.keys.toSet()) }
        var cashOutError by remember { mutableStateOf<String?>(null) }

        val splitUseCase = remember { CalculateSplitUseCase() }

        AlertDialog(
            onDismissRequest = { showCashOutDialog = false },
            title = { Text("Cash Out (Add Expense)", fontWeight = FontWeight.Bold, color = redColor) },
            text = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Paid by: $paidByName (You)",
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    Text(
                        text = "Choose Category",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        ExpenseCategory.entries.forEach { cat ->
                            FilterChip(
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat },
                                label = { Text(cat.displayName) }
                            )
                        }
                    }

                    OutlinedTextField(
                        value = amountInput,
                        onValueChange = {
                            amountInput = InputValidator.sanitizeDecimalInput(it)
                            cashOutError = null
                        },
                        label = { Text("Amount (₹)") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier.fillMaxWidth()
                    )

                    OutlinedTextField(
                        value = titleInput,
                        onValueChange = { titleInput = it; cashOutError = null },
                        label = { Text("Expense Note (Optional)") },
                        placeholder = { Text("e.g. ${selectedCategory.displayName} bill") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // White-colored Own Expense option vs Group Split
                    Surface(
                        onClick = { isOwnExpense = !isOwnExpense },
                        shape = RoundedCornerShape(10.dp),
                        color = Color.White,
                        border = BorderStroke(
                            width = if (isOwnExpense) 2.dp else 1.dp,
                            color = if (isOwnExpense) MaterialTheme.colorScheme.primary else Color(0xFFD1D5DB)
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = "Own Expense (Personal)",
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color(0xFF111827)
                            )
                            Text(
                                text = if (isOwnExpense) "Selected" else "Tap to select",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (isOwnExpense) MaterialTheme.colorScheme.primary else Color(0xFF6B7280)
                            )
                        }
                    }

                    if (!isOwnExpense) {
                        Text(
                            text = "Split Among (${splitWithIds.size} selected)",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mergedMembers.forEach { (uid, name) ->
                                val included = splitWithIds.contains(uid)
                                FilterChip(
                                    selected = included,
                                    onClick = {
                                        if (included && splitWithIds.size > 1) {
                                            splitWithIds = splitWithIds - uid
                                        } else {
                                            splitWithIds = splitWithIds + uid
                                        }
                                    },
                                    label = { Text(name) }
                                )
                            }
                        }
                    }

                    if (cashOutError != null) {
                        Text(cashOutError!!, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        val amtCheck = InputValidator.validateAmount(amountInput)
                        if (!amtCheck.isValid) {
                            cashOutError = amtCheck.errorMessage
                            return@Button
                        }
                        val amt = amountInput.toDoubleOrNull() ?: return@Button
                        val participantsList = if (isOwnExpense) {
                            listOf(paidById)
                        } else {
                            splitWithIds.toList().ifEmpty { listOf(paidById) }
                        }
                        val splitResult = splitUseCase(
                            totalAmount = amt,
                            payerId = paidById,
                            splitMode = SplitMode.EQUAL,
                            participantIds = participantsList
                        )
                        if (!splitResult.isValid) {
                            cashOutError = splitResult.errorMessage ?: "Unable to split expense."
                            return@Button
                        }
                        val payerName = mergedMembers[paidById] ?: "Traveler"
                        val expense = Expense(
                            id = "exp_${System.currentTimeMillis()}",
                            tripId = tripId,
                            title = titleInput.trim().ifBlank { selectedCategory.displayName },
                            amount = amt,
                            currency = wallet.currency,
                            category = selectedCategory,
                            paidById = paidById,
                            paidByName = payerName,
                            date = LocalDateTime.now(),
                            splitMode = SplitMode.EQUAL,
                            participantIds = participantsList,
                            shares = splitResult.shares,
                            contributions = mapOf(paidById to amt),
                            description = titleInput.trim()
                        )
                        onAddExpense(expense)
                        showCashOutDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFDC2626))
                ) {
                    Text("Save Cash Out", color = Color.White, fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showCashOutDialog = false }) { Text("Cancel") }
            }
        )
    }
}
