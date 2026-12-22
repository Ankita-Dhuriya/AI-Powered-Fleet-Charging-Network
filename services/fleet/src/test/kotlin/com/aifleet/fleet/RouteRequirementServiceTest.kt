package com.aifleet.fleet

import com.aifleet.fleet.repository.RouteRequirementRepository
import com.aifleet.fleet.service.RouteRequirementService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import java.math.BigDecimal
import java.time.Instant

class RouteRequirementServiceTest {

    private val repository =
        mock<RouteRequirementRepository>()

    private val service =
        RouteRequirementService(repository)

    @Test
    fun `rejects deadline before departure`() {
        val departure = Instant.parse(
            "2026-01-01T10:00:00Z",
        )
        val arrival = Instant.parse(
            "2026-01-01T09:00:00Z",
        )

        assertThrows(IllegalArgumentException::class.java) {
            service.create(
                tenantId = "tenant-1",
                vehicleId = "vehicle-1",
                routeId = "route-1",
                departureAt = departure,
                arrivalDeadline = arrival,
                requiredSocPercent = BigDecimal("80"),
                estimatedEnergyKwh = BigDecimal("100"),
                priority = 50,
            )
        }
    }
}