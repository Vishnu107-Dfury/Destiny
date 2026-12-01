package com.viznu.destiny.domain.usecase

import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.SplitMode
import kotlin.math.roundToInt

data class SplitResult(
    val shares: Map<String, Double>,
    val isValid: Boolean,
    val errorMessage: String? = null
)

/**
 * Validates and calculates multi-mode expense splits:
 * 1. Equal: Divides amount equally across all participants; rounding remainder is allocated to the payer.
 * 2. Percentage: Validates that percentages sum to exactly 100.0%.
 * 3. Exact: Validates that exact amounts sum to the total expense amount.
 * 4. Custom Shares: Distributes amount proportionally based on integer or float share weights.
 */
class CalculateSplitUseCase {

    operator fun invoke(
        totalAmount: Double,
        payerId: String,
        splitMode: SplitMode,
        participantIds: List<String>,
        inputShares: Map<String, Double> = emptyMap()
    ): SplitResult {
        if (totalAmount <= 0) {
            return SplitResult(emptyMap(), false, "Expense amount must be greater than zero.")
        }
        if (participantIds.isEmpty()) {
            return SplitResult(emptyMap(), false, "At least one participant must be selected.")
        }

        return when (splitMode) {
            SplitMode.EQUAL -> calculateEqualSplit(totalAmount, payerId, participantIds)
            SplitMode.PERCENTAGE -> calculatePercentageSplit(totalAmount, participantIds, inputShares)
            SplitMode.EXACT -> calculateExactSplit(totalAmount, participantIds, inputShares)
            SplitMode.CUSTOM_SHARES -> calculateCustomSharesSplit(totalAmount, payerId, participantIds, inputShares)
        }
    }

    private fun calculateEqualSplit(
        totalAmount: Double,
        payerId: String,
        participantIds: List<String>
    ): SplitResult {
        val count = participantIds.size
        // Convert to cents/paise for precise integer arithmetic
        val totalCents = (totalAmount * 100.0).roundToInt()
        val baseShareCents = totalCents / count
        val remainderCents = totalCents % count

        val resultMap = mutableMapOf<String, Double>()
        participantIds.forEachIndexed { index, memberId ->
            // Allocate 1 cent remainder to initial members or payer
            val extra = if (memberId == payerId || (index < remainderCents && !participantIds.contains(payerId))) 1 else 0
            val memberCents = baseShareCents + if (index < remainderCents) 1 else 0
            resultMap[memberId] = memberCents / 100.0
        }

        return SplitResult(resultMap, true)
    }

    private fun calculatePercentageSplit(
        totalAmount: Double,
        participantIds: List<String>,
        percentages: Map<String, Double>
    ): SplitResult {
        val totalPercentage = participantIds.sumOf { percentages[it] ?: 0.0 }
        if (kotlin.math.abs(totalPercentage - 100.0) > 0.01) {
            return SplitResult(
                emptyMap(),
                false,
                "Percentages must sum to exactly 100%. Current sum: ${String.format("%.1f", totalPercentage)}%"
            )
        }

        val resultMap = participantIds.associateWith { id ->
            val pct = percentages[id] ?: 0.0
            ((totalAmount * pct) / 100.0 * 100.0).roundToInt() / 100.0
        }
        return SplitResult(resultMap, true)
    }

    private fun calculateExactSplit(
        totalAmount: Double,
        participantIds: List<String>,
        exactAmounts: Map<String, Double>
    ): SplitResult {
        val sumExact = participantIds.sumOf { exactAmounts[it] ?: 0.0 }
        if (kotlin.math.abs(sumExact - totalAmount) > 0.02) {
            return SplitResult(
                emptyMap(),
                false,
                "Exact shares must sum to total amount ($totalAmount). Current sum: $sumExact"
            )
        }

        val resultMap = participantIds.associateWith { id -> exactAmounts[id] ?: 0.0 }
        return SplitResult(resultMap, true)
    }

    private fun calculateCustomSharesSplit(
        totalAmount: Double,
        payerId: String,
        participantIds: List<String>,
        sharesMap: Map<String, Double>
    ): SplitResult {
        val totalShares = participantIds.sumOf { sharesMap[it] ?: 1.0 }
        if (totalShares <= 0) {
            return SplitResult(emptyMap(), false, "Total shares must be greater than zero.")
        }

        val totalCents = (totalAmount * 100.0).roundToInt()
        val resultMap = mutableMapOf<String, Double>()
        var allocatedCents = 0

        participantIds.forEach { id ->
            val weight = sharesMap[id] ?: 1.0
            val memberCents = ((totalAmount * (weight / totalShares)) * 100.0).roundToInt()
            resultMap[id] = memberCents / 100.0
            allocatedCents += memberCents
        }

        // Adjust rounding difference
        val diffCents = totalCents - allocatedCents
        if (diffCents != 0 && resultMap.containsKey(payerId)) {
            resultMap[payerId] = ((resultMap[payerId] ?: 0.0) * 100.0 + diffCents) / 100.0
        }

        return SplitResult(resultMap, true)
    }
}
