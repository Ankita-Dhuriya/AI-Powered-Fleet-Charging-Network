package com.aifleet.fleet

import com.aifleet.fleet.domain.Fleet
import com.aifleet.fleet.dto.CreateFleetRequest
import com.aifleet.fleet.repository.FleetRepository
import com.aifleet.fleet.service.DuplicateFleetException
import com.aifleet.fleet.service.FleetService
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*

class FleetServiceTest {

    private val repository = mock<FleetRepository>()
    private val service = FleetService(repository)

    @Test
    fun `creates fleet`() {
        whenever(
            repository.existsByTenantIdAndName(
                "tenant-1",
                "Urban Fleet",
            ),
        ).thenReturn(false)

        whenever(repository.save(any<Fleet>()))
            .thenAnswer { it.arguments[0] as Fleet }

        val result = service.create(
            "tenant-1",
            CreateFleetRequest(
                name = " Urban Fleet ",
                description = "City operations",
            ),
        )

        assertEquals("Urban Fleet", result.name)
        assertEquals("tenant-1", result.tenantId)
    }

    @Test
    fun `rejects duplicate fleet`() {
        whenever(
            repository.existsByTenantIdAndName(
                "tenant-1",
                "Urban Fleet",
            ),
        ).thenReturn(true)

        assertThrows(DuplicateFleetException::class.java) {
            service.create(
                "tenant-1",
                CreateFleetRequest("Urban Fleet"),
            )
        }
    }
}