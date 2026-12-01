package com.viznu.destiny.data.remote

import com.viznu.destiny.domain.model.GuidePreference
import com.viznu.destiny.domain.model.PublicServiceRecommendation
import com.viznu.destiny.domain.model.PublicTransportType

/**
 * Public Transport & External Travel Booking Recommendations (Part 7 & 8)
 * Clearly distinguishes scheduled/recommended services from verified live seat availability.
 */
object PublicTravelAdvisorService {

    data class AirportInfo(
        val city: String,
        val airportName: String,
        val iataCode: String
    )

    private val knownAirports = mapOf(
        "chennai" to AirportInfo("Chennai", "Chennai International Airport", "MAA"),
        "bengaluru" to AirportInfo("Bengaluru", "Kempegowda International Airport", "BLR"),
        "bangalore" to AirportInfo("Bengaluru", "Kempegowda International Airport", "BLR"),
        "mumbai" to AirportInfo("Mumbai", "Chhatrapati Shivaji Maharaj International Airport", "BOM"),
        "delhi" to AirportInfo("New Delhi", "Indira Gandhi International Airport", "DEL"),
        "new delhi" to AirportInfo("New Delhi", "Indira Gandhi International Airport", "DEL"),
        "goa" to AirportInfo("Goa", "Manohar / Dabolim Airport", "GOX / GOI"),
        "jaipur" to AirportInfo("Jaipur", "Jaipur International Airport", "JAI"),
        "kochi" to AirportInfo("Kochi", "Cochin International Airport", "COK"),
        "coimbatore" to AirportInfo("Coimbatore", "Coimbatore International Airport", "CJB"),
        "madurai" to AirportInfo("Madurai", "Madurai Airport", "IXM"),
        "hyderabad" to AirportInfo("Hyderabad", "Rajiv Gandhi International Airport", "HYD"),
        "kolkata" to AirportInfo("Kolkata", "Netaji Subhas Chandra Bose International Airport", "CCU"),
        "varanasi" to AirportInfo("Varanasi", "Lal Bahadur Shastri Airport", "VNS"),
        "udaipur" to AirportInfo("Udaipur", "Maharana Pratap Airport", "UDR"),
        "leh" to AirportInfo("Leh", "Kushok Bakula Rimpochee Airport", "IXL"),
        "srinagar" to AirportInfo("Srinagar", "Sheikh ul-Alam International Airport", "SXR"),
        "port blair" to AirportInfo("Port Blair", "Veer Savarkar International Airport", "IXZ")
    )

    private val nearestAirportFallback = mapOf(
        "ooty" to "Coimbatore (CJB, ~88 km by road/toy train)",
        "munnar" to "Kochi (COK, ~110 km by road)",
        "kodaikanal" to "Madurai (IXM, ~120 km by road)",
        "manali" to "Bhuntar / Kullu (KUU, ~50 km) or Chandigarh (IXC)",
        "shimla" to "Chandigarh (IXC, ~115 km)",
        "rishikesh" to "Dehradun Jolly Grant (DED, ~21 km)",
        "hampi" to "Hubballi (HBX, ~165 km) or Jindal Vijayanagar (VDY)",
        "pondicherry" to "Chennai (MAA, ~135 km by ECR road)",
        "thanjavur" to "Tiruchirappalli (TRZ, ~58 km)"
    )

    fun availablePublicModes(distanceKm: Double): List<PublicTransportType> {
        return buildList {
            add(PublicTransportType.BUS)
            if (distanceKm >= 40.0) add(PublicTransportType.TRAIN)
            if (distanceKm >= 220.0) add(PublicTransportType.FLIGHT)
        }
    }

    fun getRecommendations(
        origin: String,
        destination: String,
        transportType: PublicTransportType,
        distanceKm: Double,
        guidePreference: GuidePreference
    ): List<PublicServiceRecommendation> {
        val list = mutableListOf<PublicServiceRecommendation>()

        when (transportType) {
            PublicTransportType.TRAIN -> {
                val estHours = (distanceKm / 55.0).coerceAtLeast(1.5)
                list.add(
                    PublicServiceRecommendation(
                        providerName = "IRCTC Official Rail",
                        serviceType = "Train",
                        title = "$origin Junction → $destination Rail Corridor",
                        description = "Check scheduled Express / Superfast / Vande Bharat trains, coaches (SL, 3A, 2A, CC) & live PNR/seat availability on IRCTC.",
                        routeSummary = "$origin → Intermediate Junctions → $destination",
                        scheduleOrDuration = "Est. ~${String.format("%.1f", estHours)} hrs (Scheduled reference)",
                        estimatedFare = "₹${(220 + distanceKm * 1.1).toInt()} – ₹${(650 + distanceKm * 2.2).toInt()}",
                        bookingUrl = "https://www.irctc.co.in/nget/train-search",
                        isVerifiedLive = false
                    )
                )
                list.add(
                    PublicServiceRecommendation(
                        providerName = "IRCTC eCatering (Food on Track)",
                        serviceType = "Train Food",
                        title = "Station-Based Meal Ordering",
                        description = "Browse station restaurants and order meals delivered to your seat at major en-route halts.",
                        routeSummary = "Available at major junction halts",
                        scheduleOrDuration = "Order at least 2 hrs before station arrival",
                        estimatedFare = "Menu-based (External)",
                        bookingUrl = "https://www.ecatering.irctc.co.in/",
                        isVerifiedLive = false
                    )
                )
            }

            PublicTransportType.BUS -> {
                val estHours = (distanceKm / 45.0).coerceAtLeast(1.0)
                val govOperator = recommendStateBusOperator(origin, destination)
                list.add(
                    PublicServiceRecommendation(
                        providerName = govOperator.first,
                        serviceType = "Gov Bus",
                        title = "${govOperator.first} State Express / AC Bus",
                        description = govOperator.second,
                        routeSummary = "$origin Bus Terminus → $destination Bus Stand",
                        scheduleOrDuration = "Est. ~${String.format("%.1f", estHours)} hrs (Scheduled)",
                        estimatedFare = "₹${(120 + distanceKm * 1.1).toInt()} – ₹${(280 + distanceKm * 1.8).toInt()}",
                        bookingUrl = govOperator.third,
                        isVerifiedLive = false
                    )
                )
                list.add(
                    PublicServiceRecommendation(
                        providerName = "redBus",
                        serviceType = "Private Bus",
                        title = "Private Volvo / Sleeper / AC Seater Coaches",
                        description = "Compare private operators, boarding points, ratings & live seat maps.",
                        routeSummary = "$origin → $destination",
                        scheduleOrDuration = "Multiple daily departures",
                        estimatedFare = "₹${(250 + distanceKm * 1.5).toInt()} – ₹${(550 + distanceKm * 2.6).toInt()}",
                        bookingUrl = "https://www.redbus.in/",
                        isVerifiedLive = false
                    )
                )
            }

            PublicTransportType.FLIGHT -> {
                val origAirport = findAirport(origin)
                val destAirport = findAirport(destination)
                val nearestDest = nearestAirportFallback[destination.lowercase().trim()]
                val flightHours = (distanceKm / 700.0 + 0.8).coerceAtLeast(1.0)

                if (destAirport != null) {
                    list.add(
                        PublicServiceRecommendation(
                            providerName = "IndiGo / Air India / Skyscanner",
                            serviceType = "Flight",
                            title = "${origAirport?.iataCode ?: origin} → ${destAirport.iataCode} (${destAirport.airportName})",
                            description = "Direct or 1-stop commercial flights. Verify live fares and baggage rules on the airline or aggregator.",
                            routeSummary = "${origAirport?.city ?: origin} → ${destAirport.city}",
                            scheduleOrDuration = "Est. flight ~${String.format("%.1f", flightHours)} hrs",
                            estimatedFare = "₹${(3200 + distanceKm * 2.5).toInt()} – ₹${(6500 + distanceKm * 4.2).toInt()}",
                            bookingUrl = "https://www.skyscanner.co.in/",
                            isVerifiedLive = false
                        )
                    )
                } else {
                    list.add(
                        PublicServiceRecommendation(
                            providerName = "Nearest Airport Advisory",
                            serviceType = "Flight + Road/Rail",
                            title = "$destination does not have a commercial airport",
                            description = if (nearestDest != null) {
                                "Nearest airport: $nearestDest. Complete the final leg by cab, bus, or local train."
                            } else {
                                "No direct airport detected in $destination. Search flights to the nearest major hub and continue via road or rail."
                            },
                            routeSummary = "${origAirport?.iataCode ?: origin} → Nearest Hub → $destination",
                            scheduleOrDuration = "Flight + road/rail transfer",
                            estimatedFare = "Check live aggregator fares",
                            bookingUrl = "https://www.skyscanner.co.in/",
                            isVerifiedLive = false
                        )
                    )
                }
            }
        }

        if (guidePreference == GuidePreference.GUIDED || guidePreference == GuidePreference.PACKAGE) {
            list.add(
                PublicServiceRecommendation(
                    providerName = "GT Holidays",
                    serviceType = if (guidePreference == GuidePreference.PACKAGE) "Travel Package" else "Guided Travel",
                    title = "$destination Guided Tour & Holiday Packages",
                    description = "Curated $destination packages with hotel, local transfers & guided sightseeing (external provider).",
                    routeSummary = "$origin ↔ $destination",
                    scheduleOrDuration = "Customisable multi-day packages",
                    estimatedFare = "Quote on provider site",
                    bookingUrl = "https://www.gtholidays.in/",
                    isVerifiedLive = false
                )
            )
        }

        return list
    }

    private fun findAirport(place: String): AirportInfo? {
        val lower = place.lowercase().trim()
        return knownAirports.entries.firstOrNull { lower.contains(it.key) }?.value
    }

    private fun recommendStateBusOperator(origin: String, destination: String): Triple<String, String, String> {
        val combined = "$origin $destination".lowercase()
        return when {
            combined.contains("chennai") || combined.contains("ooty") || combined.contains("madurai") ||
                combined.contains("pondicherry") || combined.contains("thanjavur") || combined.contains("tamil") ->
                Triple("TNSTC / SETC", "Official Tamil Nadu State Transport buses (Ultra Deluxe, AC Sleeper, Express).", "https://www.tnstc.in/")
            combined.contains("bengaluru") || combined.contains("bangalore") || combined.contains("mysuru") ||
                combined.contains("hampi") || combined.contains("coorg") || combined.contains("karnataka") ->
                Triple("KSRTC", "Official Karnataka State Road Transport Corporation (Airavat, Ambari, Express).", "https://ksrtc.in/")
            combined.contains("munnar") || combined.contains("kochi") || combined.contains("kerala") ->
                Triple("Kerala RTC (KSRTC)", "Official Kerala State Road Transport buses connecting hill stations & cities.", "https://www.onlineksrtcswift.com/")
            else ->
                Triple("State RTC / Public Bus", "Check your state's official road transport corporation for economical public fares.", "https://www.redbus.in/")
        }
    }
}
