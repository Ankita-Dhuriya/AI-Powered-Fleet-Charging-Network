package com.aifleet.fleet

import com.aifleet.fleet.repository.DepotRepository
import com.aifleet.fleet.service.DepotService
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import java.math.BigDecimal

class DepotServiceTest {

    private val repository = mock<DepotRepository>()
    private val service = DepotService(repository)

    @Test
    fun `rejects invalid latitude`() {
        assertThrows(IllegalArgumentException::class.java) {
            service.create(
                tenantId = "tenant-1",
                fleetId = "fleet-1",
                name = "Depot",
                latitude = BigDecimal("91"),
                longitude = BigDecimal("10"),
                maxGridPowerKw = BigDecimal("1000"),
                parkingCapacity = 10,
            )
        }
    }
}