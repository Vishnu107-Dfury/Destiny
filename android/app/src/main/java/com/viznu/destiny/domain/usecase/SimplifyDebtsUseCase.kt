package com.viznu.destiny.domain.usecase

import com.viznu.destiny.domain.model.Expense
import kotlin.math.min
import kotlin.math.roundToInt

data class MemberBalance(
    val userId: String,
    val userName: String,
    val netBalance: Double // Positive = Creditor (owed money), Negative = Debtor (owes money)
)

data class MemberFinancialSummary(
    val userId: String,
    val userName: String,
    val totalPaidOrContributed: Double,
    val totalShare: Double,
    val netBalance: Double
)

data class SimplifiedTransaction(
    val fromUserId: String,
    val fromUserName: String,
    val toUserId: String,
    val toUserName: String,
    val amount: Double,
    val currency: String = "INR",
    val upiIntentUri: String = ""
)

/**
 * Greedy Debt Simplification Algorithm + Multi-Contributor Ledger (Part 9 & 10)
 */
class SimplifyDebtsUseCase {

    fun calculateMemberLedgers(
        members: Map<String, String>,
        expenses: List<Expense>
    ): List<MemberFinancialSummary> {
        val paidCents = mutableMapOf<String, Long>()
        val shareCents = mutableMapOf<String, Long>()
        members.keys.forEach {
            paidCents[it] = 0L
            shareCents[it] = 0L
        }

        for (expense in expenses) {
            val totalCents = (expense.amount * 100.0).roundToInt().toLong()

            // Credit all contributors if multi-contributor map is provided; otherwise credit paidById
            if (expense.contributions.isNotEmpty()) {
                expense.contributions.forEach { (uid, contribAmount) ->
                    val c = (contribAmount * 100.0).roundToInt().toLong()
                    paidCents[uid] = (paidCents[uid] ?: 0L) + c
                }
            } else {
                paidCents[expense.paidById] = (paidCents[expense.paidById] ?: 0L) + totalCents
            }

            // Debit participants according to shares
            if (expense.shares.isNotEmpty()) {
                expense.shares.forEach { (participantId, shareAmount) ->
                    val s = (shareAmount * 100.0).roundToInt().toLong()
                    shareCents[participantId] = (shareCents[participantId] ?: 0L) + s
                }
            } else if (expense.participantIds.isNotEmpty()) {
                val count = expense.participantIds.size
                val baseCents = totalCents / count
                val rem = (totalCents % count).toInt()
                expense.participantIds.forEachIndexed { index, participantId ->
                    val debit = baseCents + if (index < rem) 1L else 0L
                    shareCents[participantId] = (shareCents[participantId] ?: 0L) + debit
                }
            }
        }

        val allIds = (members.keys + paidCents.keys + shareCents.keys).distinct()
        return allIds.map { uid ->
            val paid = (paidCents[uid] ?: 0L) / 100.0
            val share = (shareCents[uid] ?: 0L) / 100.0
            val net = ((paidCents[uid] ?: 0L) - (shareCents[uid] ?: 0L)) / 100.0
            MemberFinancialSummary(
                userId = uid,
                userName = members[uid] ?: "Member ${uid.take(4)}",
                totalPaidOrContributed = paid,
                totalShare = share,
                netBalance = net
            )
        }
    }

    operator fun invoke(
        members: Map<String, String>,
        expenses: List<Expense>,
        currency: String = "INR"
    ): List<SimplifiedTransaction> {
        val balanceCents = mutableMapOf<String, Long>()
        members.keys.forEach { balanceCents[it] = 0L }

        for (expense in expenses) {
            val totalCents = (expense.amount * 100.0).roundToInt().toLong()

            if (expense.contributions.isNotEmpty()) {
                expense.contributions.forEach { (uid, contribAmount) ->
                    val c = (contribAmount * 100.0).roundToInt().toLong()
                    balanceCents[uid] = (balanceCents[uid] ?: 0L) + c
                }
            } else {
                balanceCents[expense.paidById] = (balanceCents[expense.paidById] ?: 0L) + totalCents
            }

            if (expense.shares.isNotEmpty()) {
                expense.shares.forEach { (participantId, shareAmount) ->
                    val shareCents = (shareAmount * 100.0).roundToInt().toLong()
                    balanceCents[participantId] = (balanceCents[participantId] ?: 0L) - shareCents
                }
            } else if (expense.participantIds.isNotEmpty()) {
                val count = expense.participantIds.size
                val baseCents = totalCents / count
                val rem = (totalCents % count).toInt()
                expense.participantIds.forEachIndexed { index, participantId ->
                    val debit = baseCents + if (index < rem) 1L else 0L
                    balanceCents[participantId] = (balanceCents[participantId] ?: 0L) - debit
                }
            }
        }

        data class BalanceRecord(val userId: String, var amountCents: Long)

        val debtors = mutableListOf<BalanceRecord>()
        val creditors = mutableListOf<BalanceRecord>()

        for ((userId, cents) in balanceCents) {
            if (cents < -1L) {
                debtors.add(BalanceRecord(userId, -cents))
            } else if (cents > 1L) {
                creditors.add(BalanceRecord(userId, cents))
            }
        }

        debtors.sortByDescending { it.amountCents }
        creditors.sortByDescending { it.amountCents }

        val transactions = mutableListOf<SimplifiedTransaction>()
        var dIdx = 0
        var cIdx = 0

        while (dIdx < debtors.size && cIdx < creditors.size) {
            val debtor = debtors[dIdx]
            val creditor = creditors[cIdx]

            val settleCents = min(debtor.amountCents, creditor.amountCents)
            if (settleCents > 0) {
                val settleAmount = settleCents / 100.0
                val debtorName = members[debtor.userId] ?: "Member ${debtor.userId.take(4)}"
                val creditorName = members[creditor.userId] ?: "Member ${creditor.userId.take(4)}"

                val upiUri = "upi://pay?pa=destiny.travel@upi&pn=${creditorName.replace(" ", "%20")}&am=$settleAmount&cu=INR&tn=Destiny%20Settlement"

                transactions.add(
                    SimplifiedTransaction(
                        fromUserId = debtor.userId,
                        fromUserName = debtorName,
                        toUserId = creditor.userId,
                        toUserName = creditorName,
                        amount = settleAmount,
                        currency = currency,
                        upiIntentUri = upiUri
                    )
                )

                debtor.amountCents -= settleCents
                creditor.amountCents -= settleCents
            }

            if (debtor.amountCents <= 1L) dIdx++
            if (creditor.amountCents <= 1L) cIdx++
        }

        return transactions
    }
}
