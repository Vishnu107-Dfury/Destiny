package com.viznu.destiny

import com.viznu.destiny.data.remote.PlaceGeocodingService
import com.viznu.destiny.data.remote.PublicTravelAdvisorService
import com.viznu.destiny.domain.model.Expense
import com.viznu.destiny.domain.model.ExpenseCategory
import com.viznu.destiny.domain.model.GuidePreference
import com.viznu.destiny.domain.model.PrivateTransportType
import com.viznu.destiny.domain.model.PublicTransportType
import com.viznu.destiny.domain.model.SplitMode
import com.viznu.destiny.domain.usecase.SimplifyDebtsUseCase
import com.viznu.destiny.domain.validation.InputValidator
import com.viznu.destiny.feature.trips.extractDestinyInviteCode
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDateTime

class FeatureEnhancement02Test {

    @Test
    fun test1_invalidDestinationsAreRejected() {
        assertFalse(InputValidator.isPlausibleDestinationQuery(""))
        assertFalse(InputValidator.isPlausibleDestinationQuery("123456"))
        assertFalse(InputValidator.isPlausibleDestinationQuery("aaaa"))
        assertFalse(InputValidator.isPlausibleDestinationQuery("x"))
        assertTrue(InputValidator.isPlausibleDestinationQuery("Chennai"))
        assertTrue(InputValidator.isPlausibleDestinationQuery("Ooty"))
    }

    @Test
    fun test2_privateTransportOptionsContainOnlyPrivateVehicles() {
        val names = PrivateTransportType.entries.map { it.displayName }
        assertTrue(names.contains("Own Car"))
        assertTrue(names.contains("Bike"))
        assertTrue(names.contains("Rental Car"))
        assertTrue(names.contains("Rental Bike"))
        assertTrue(names.contains("Private Cab"))
        assertFalse(names.any { it.contains("Train", ignoreCase = true) })
        assertFalse(names.any { it.contains("Flight", ignoreCase = true) })
    }

    @Test
    fun test7_8_9_publicTravelRecommendationsMatchRouteAndMode() {
        val modesShort = PublicTravelAdvisorService.availablePublicModes(150.0)
        assertTrue(PublicTransportType.BUS in modesShort)
        assertTrue(PublicTransportType.TRAIN in modesShort)
        assertFalse(PublicTransportType.FLIGHT in modesShort)

        val modesLong = PublicTravelAdvisorService.availablePublicModes(550.0)
        assertTrue(PublicTransportType.FLIGHT in modesLong)

        val trainRecs = PublicTravelAdvisorService.getRecommendations(
            "Chennai", "Madurai", PublicTransportType.TRAIN, 460.0, GuidePreference.INDEPENDENT
        )
        assertTrue(trainRecs.any { it.providerName.contains("IRCTC") })

        val busRecs = PublicTravelAdvisorService.getRecommendations(
            "Chennai", "Pondicherry", PublicTransportType.BUS, 150.0, GuidePreference.INDEPENDENT
        )
        assertTrue(busRecs.any { it.providerName.contains("TNSTC") })
        assertTrue(busRecs.any { it.providerName.contains("redBus") })

        val ootyFlightRecs = PublicTravelAdvisorService.getRecommendations(
            "Chennai", "Ooty", PublicTransportType.FLIGHT, 530.0, GuidePreference.PACKAGE
        )
        assertTrue(ootyFlightRecs.any { it.description.contains("Coimbatore") })
        assertTrue(ootyFlightRecs.any { it.providerName.contains("GT Holidays") })
    }

    @Test
    fun test10_multiContributorExpenseAndDebtCalculation() {
        val members = mapOf(
            "arun" to "Arun",
            "rahul" to "Rahul",
            "kavin" to "Kavin",
            "sanjay" to "Sanjay"
        )
        val expense = Expense(
            id = "exp_dinner",
            tripId = "trip_1",
            title = "Group Dinner",
            amount = 1200.0,
            category = ExpenseCategory.FOOD,
            paidById = "arun",
            paidByName = "Arun",
            date = LocalDateTime.now(),
            splitMode = SplitMode.EQUAL,
            participantIds = listOf("arun", "rahul", "kavin", "sanjay"),
            shares = mapOf(
                "arun" to 300.0,
                "rahul" to 300.0,
                "kavin" to 300.0,
                "sanjay" to 300.0
            ),
            contributions = mapOf(
                "arun" to 1000.0,
                "rahul" to 200.0
            )
        )

        val useCase = SimplifyDebtsUseCase()
        val ledgers = useCase.calculateMemberLedgers(members, listOf(expense)).associateBy { it.userId }
        assertEquals(700.0, ledgers["arun"]!!.netBalance, 0.01)
        assertEquals(-100.0, ledgers["rahul"]!!.netBalance, 0.01)
        assertEquals(-300.0, ledgers["kavin"]!!.netBalance, 0.01)
        assertEquals(-300.0, ledgers["sanjay"]!!.netBalance, 0.01)

        val settlements = useCase(members, listOf(expense))
        assertEquals(3, settlements.size)
        assertEquals(700.0, settlements.sumOf { it.amount }, 0.01)
        assertTrue(settlements.all { it.toUserId == "arun" })
    }

    @Test
    fun test11_strictInputValidation() {
        assertFalse(InputValidator.validateAmount("abc").isValid)
        assertFalse(InputValidator.validateAmount("-50").isValid)
        assertTrue(InputValidator.validateAmount("1250.50").isValid)

        assertFalse(InputValidator.validatePersonName("12345").isValid)
        assertTrue(InputValidator.validatePersonName("Vishnu Bharathi").isValid)

        assertFalse(InputValidator.validateEmail("bad-email").isValid)
        assertTrue(InputValidator.validateEmail("user@destiny.app").isValid)

        assertFalse(InputValidator.validatePhone("123").isValid)
        assertTrue(InputValidator.validatePhone("9876543210").isValid)
    }

    @Test
    fun test12_extractDestinyInviteCodeFromQrPayloads() {
        assertEquals("DST-AB12CD", extractDestinyInviteCode("https://destiny.app/join/dst-ab12cd"))
        assertEquals("DST-AB12CD", extractDestinyInviteCode("https://destiny.app/join/DST-AB12CD?ref=qr"))
        assertEquals("DST-99XY11", extractDestinyInviteCode("destiny://open?code=dst-99xy11&src=share"))
        assertEquals("DST-1234AB", extractDestinyInviteCode("  dst-1234ab  "))
    }

    @Test
    fun test13_indiaOnlyBoundsAndForeignKeywordFiltering() {
        // Chennai & Leh inside India
        assertTrue(PlaceGeocodingService.isInsideIndiaBounds(13.0827, 80.2707))
        assertTrue(PlaceGeocodingService.isInsideIndiaBounds(34.1526, 77.5771))
        // London, Paris, Singapore outside India
        assertFalse(PlaceGeocodingService.isInsideIndiaBounds(51.5074, -0.1278))
        assertFalse(PlaceGeocodingService.isInsideIndiaBounds(48.8566, 2.3522))
        assertFalse(PlaceGeocodingService.isInsideIndiaBounds(1.3521, 103.8198))

        assertTrue(PlaceGeocodingService.containsForeignPlaceKeyword("Eiffel Tower, Paris, France"))
        assertTrue(PlaceGeocodingService.containsForeignPlaceKeyword("Marina Bay Sands Singapore"))
        assertFalse(PlaceGeocodingService.containsForeignPlaceKeyword("Marina Beach, Chennai, Tamil Nadu, India"))
    }
}
