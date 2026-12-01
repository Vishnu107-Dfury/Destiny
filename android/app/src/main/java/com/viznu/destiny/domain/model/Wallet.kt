package com.viznu.destiny.domain.model

import java.time.LocalDateTime

enum class ExpenseCategory(val displayName: String) {
    FOOD("Food"),
    HOTEL("Accommodation"),
    TRANSPORT("Transportation"),
    PETROL("Fuel"),
    SHOPPING("Shopping"),
    ENTERTAINMENT("Entertainment"),
    TICKETS("Tickets & Attractions"),
    EMERGENCY("Emergency"),
    OTHER("Other")
}

enum class SplitMode(val displayName: String) {
    EQUAL("Equal"),
    PERCENTAGE("Percentage"),
    EXACT("Exact Amount"),
    CUSTOM_SHARES("Itemized / Shares")
}

data class Expense(
    val id: String,
    val tripId: String,
    val title: String,
    val amount: Double,
    val currency: String = "INR",
    val category: ExpenseCategory,
    val paidById: String,
    val paidByName: String,
    val date: LocalDateTime,
    val splitMode: SplitMode = SplitMode.EQUAL,
    val participantIds: List<String>,
    val shares: Map<String, Double> = emptyMap(),
    val contributions: Map<String, Double> = emptyMap(),
    val description: String = "",
    val paymentMethod: String = "UPI",
    val receiptUrl: String? = null,
    val isPendingSync: Boolean = false
)

data class Wallet(
    val tripId: String,
    val totalContributed: Double,
    val totalSpent: Double,
    val emergencyFund: Double = 0.0,
    val reserveFund: Double = 0.0,
    val currency: String = "INR"
) {
    val remainingBalance: Double
        get() = totalContributed - totalSpent

    val spendPercentage: Float
        get() = if (totalContributed > 0) ((totalSpent / totalContributed) * 100f).toFloat().coerceIn(0f, 100f) else 0f
}
