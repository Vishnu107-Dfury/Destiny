package com.viznu.destiny.domain.usecase

import com.viznu.destiny.domain.model.SplitMode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculateSplitUseCaseTest {

    private val useCase = CalculateSplitUseCase()

    @Test
    fun equalSplit_allocatesRemainderAccurately() {
        val participants = listOf("user_1", "user_2", "user_3")
        val totalAmount = 100.0 // 100 / 3 = 33.33 with 1 cent/paise remainder

        val result = useCase(
            totalAmount = totalAmount,
            payerId = "user_1",
            splitMode = SplitMode.EQUAL,
            participantIds = participants
        )

        assertTrue(result.isValid)
        val shares = result.shares

        // Total of individual shares must match exact total
        val sum = shares.values.sum()
        assertEquals(100.0, sum, 0.001)

        // First participant receives the extra remainder cent
        assertEquals(33.34, shares["user_1"]!!, 0.001)
        assertEquals(33.33, shares["user_2"]!!, 0.001)
        assertEquals(33.33, shares["user_3"]!!, 0.001)
    }

    @Test
    fun percentageSplit_succeedsWhenSumIs100() {
        val participants = listOf("user_1", "user_2")
        val percentages = mapOf("user_1" to 60.0, "user_2" to 40.0)

        val result = useCase(
            totalAmount = 2500.0,
            payerId = "user_1",
            splitMode = SplitMode.PERCENTAGE,
            participantIds = participants,
            inputShares = percentages
        )

        assertTrue(result.isValid)
        val shares = result.shares

        assertEquals(1500.0, shares["user_1"]!!, 0.001)
        assertEquals(1000.0, shares["user_2"]!!, 0.001)
        assertEquals(2500.0, shares.values.sum(), 0.001)
    }

    @Test
    fun percentageSplit_failsWhenSumIsNot100() {
        val participants = listOf("user_1", "user_2")
        val invalidPercentages = mapOf("user_1" to 50.0, "user_2" to 40.0) // sum = 90%

        val result = useCase(
            totalAmount = 1000.0,
            payerId = "user_1",
            splitMode = SplitMode.PERCENTAGE,
            participantIds = participants,
            inputShares = invalidPercentages
        )

        assertTrue(!result.isValid)
        assertTrue(result.errorMessage?.contains("100%") == true)
    }

    @Test
    fun exactSplit_validatesSumEqualsTotal() {
        val participants = listOf("user_1", "user_2")
        val exactInputs = mapOf("user_1" to 450.0, "user_2" to 550.0)

        val result = useCase(
            totalAmount = 1000.0,
            payerId = "user_1",
            splitMode = SplitMode.EXACT,
            participantIds = participants,
            inputShares = exactInputs
        )

        assertTrue(result.isValid)
        val shares = result.shares
        assertEquals(450.0, shares["user_1"]!!, 0.001)
        assertEquals(550.0, shares["user_2"]!!, 0.001)
    }

    @Test
    fun customShares_dividesProportionately() {
        val participants = listOf("user_1", "user_2")
        val shareInputs = mapOf("user_1" to 1.0, "user_2" to 3.0) // 1:3 ratio

        val result = useCase(
            totalAmount = 1200.0,
            payerId = "user_1",
            splitMode = SplitMode.CUSTOM_SHARES,
            participantIds = participants,
            inputShares = shareInputs
        )

        assertTrue(result.isValid)
        val shares = result.shares
        assertEquals(300.0, shares["user_1"]!!, 0.001)
        assertEquals(900.0, shares["user_2"]!!, 0.001)
    }
}
