package com.viznu.destiny.domain.usecase

import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.ExpenseCategory
import com.viznu.destiny.domain.model.SplitMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class SimplifyDebtsUseCaseTest {

    private val useCase = SimplifyDebtsUseCase()

    @Test
    fun simplifyDebts_reducesToOptimalTransfers() {
        val members = mapOf(
            "user_a" to "Alice",
            "user_b" to "Bob",
            "user_c" to "Charlie"
        )

        // Expense: Alice paid 300 for Alice, Bob, and Charlie (each share 100)
        val expense = Expense(
            id = "exp_test_1",
            tripId = "trip_test",
            title = "Test Hotel",
            amount = 300.0,
            category = ExpenseCategory.HOTEL,
            paidById = "user_a",
            paidByName = "Alice",
            date = LocalDateTime.now(),
            splitMode = SplitMode.EQUAL,
            participantIds = listOf("user_a", "user_b", "user_c"),
            shares = mapOf("user_a" to 100.0, "user_b" to 100.0, "user_c" to 100.0)
        )

        val transfers = useCase(
            members = members,
            expenses = listOf(expense)
        )

        // Must reduce mutual debts into 2 transfers
        assertEquals(2, transfers.size)

        // Bob owes Alice 100
        val transferFromB = transfers.find { it.fromUserId == "user_b" }
        assertEquals(100.0, transferFromB!!.amount, 0.001)
        assertEquals("user_a", transferFromB.toUserId)
        assertTrue(transferFromB.upiIntentUri.contains("upi://pay"))

        // Charlie owes Alice 100
        val transferFromC = transfers.find { it.fromUserId == "user_c" }
        assertEquals(100.0, transferFromC!!.amount, 0.001)
        assertEquals("user_a", transferFromC.toUserId)
    }

    @Test
    fun simplifyDebts_zeroExpensesProduceZeroTransfers() {
        val members = mapOf(
            "user_a" to "Alice",
            "user_b" to "Bob"
        )
        val transfers = useCase(members, emptyList())
        assertTrue(transfers.isEmpty())
    }
}
