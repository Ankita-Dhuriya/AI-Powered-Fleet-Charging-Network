package com.aifleet.scheduler

import com.aifleet.scheduler.domain.ChargingSchedule
import com.aifleet.scheduler.domain.ScheduleStatus
import com.aifleet.scheduler.repository.ScheduleRepository
import com.aifleet.scheduler.service.ScheduleVersionService
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.time.Instant
import java.util.UUID

class ScheduleVersionServiceTest {

    private val repository = mock<ScheduleRepository>()
    private val service = ScheduleVersionService(repository)

    @Test
    fun `first version is one`() {
        val tenant = UUID.randomUUID()
        val vehicle = UUID.randomUUID()

        whenever(
            repository.findActiveByVehicle(tenant, vehicle)
        ).thenReturn(null)

        assertThat(
            service.nextVersion(tenant, vehicle)
        ).isEqualTo(1L)
    }

    @Test
    fun `stale version is rejected`() {
        val schedule = ChargingSchedule(
            id = UUID.randomUUID(),
            tenantId = UUID.randomUUID(),
            vehicleId = UUID.randomUUID(),
            version = 5,
            status = ScheduleStatus.ACTIVE,
            startAt = Instant.parse("2026-01-01T00:00:00Z"),
            endAt = Instant.parse("2026-01-01T01:00:00Z"),
            allocatedPowerKw = 20.0,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )

        assertThatThrownBy {
            service.requireNewerVersion(schedule, 5)
        }.isInstanceOf(IllegalStateException::class.java)
    }
}