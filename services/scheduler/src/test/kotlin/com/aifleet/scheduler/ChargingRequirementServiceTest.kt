package com.aifleet.scheduler

import com.aifleet.scheduler.domain.ChargingRequirement
import com.aifleet.scheduler.repository.CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63
import com.aifleet.scheduler.service.ChargingRequirementService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

class CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63 {

    private val repository = mock<CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63>()
    private val service = ChargingRequirementService(repository)

    @Test
    fun `create persists charging requirement`() {
        val requirement = ChargingRequirement(
            id = UUID.randomUUID(),
            tenantId = UUID.randomUUID(),
            vehicleId = UUID.randomUUID(),
            requiredEnergyKwh = 100.0,
            minimumSocPercent = 20.0,
            targetSocPercent = 90.0,
            earliestStart = Instant.parse("2026-01-01T00:00:00Z"),
            deadline = Instant.parse("2026-01-01T04:00:00Z"),
        )

        whenever(repository.save(requirement)).thenReturn(requirement)

        assertThat(service.create(requirement)).isEqualTo(requirement)
    }
}