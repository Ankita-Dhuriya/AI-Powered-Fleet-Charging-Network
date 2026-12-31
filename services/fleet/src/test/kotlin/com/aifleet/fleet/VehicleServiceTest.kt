package com.aifleet.fleet

import com.aifleet.fleet.domain.Vehicle
import com.aifleet.fleet.dto.CreateVehicleRequest
import com.aifleet.fleet.repository.VehicleRepository
import com.aifleet.fleet.service.VehicleService
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.math.BigDecimal

class VehicleServiceTest {

    private val repository = mock<VehicleRepository>()
    private val service = VehicleService(repository)

    @Test
    fun `creates vehicle`() {
        whenever(
            repository.existsByTenantIdAndExternalId(
                "tenant-1",
                "BUS-001",
            ),
        ).thenReturn(false)

        whenever(repository.save(any<Vehicle>()))
            .thenAnswer { it.arguments[0] as Vehicle }

        val vehicle = service.create(
            "tenant-1",
            CreateVehicleRequest(
                externalId = "BUS-001",
                name = "Bus 001",
                fleetId = "fleet-1",
                batteryCapacityKwh = BigDecimal("350"),
                maximumChargePowerKw = BigDecimal("150"),
            ),
        )

        assertEquals("BUS-001", vehicle.externalId)
        assertEquals(
            BigDecimal("50.00"),
            vehicle.currentSocPercent,
        )
    }

    @Test
    fun `rejects duplicate externalId within tenant`() {
        whenever(
            repository.existsByTenantIdAndExternalId(
                "tenant-1",
                "BUS-001",
            ),
        ).thenReturn(true)

        assertThrows(IllegalStateException::class.java) {
            service.create(
                "tenant-1",
                CreateVehicleRequest(
                    externalId = "BUS-001",
                    name = "Bus 001",
                    fleetId = "fleet-1",
                    batteryCapacityKwh = BigDecimal("350"),
                    maximumChargePowerKw = BigDecimal("150"),
                ),
            )
        }

        verify(repository, never()).save(any())
    }

    @Test
    fun `rejects non-positive battery capacity`() {
        whenever(
            repository.existsByTenantIdAndExternalId(
                "tenant-1",
                "BUS-002",
            ),
        ).thenReturn(false)

        assertThrows(IllegalArgumentException::class.java) {
            service.create(
                "tenant-1",
                CreateVehicleRequest(
                    externalId = "BUS-002",
                    name = "Bus 002",
                    fleetId = "fleet-1",
                    batteryCapacityKwh = BigDecimal.ZERO,
                    maximumChargePowerKw = BigDecimal("150"),
                ),
            )
        }
    }
}
```[cite: 8]