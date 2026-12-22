package com.aifleet.scheduler

import com.aifleet.scheduler.domain.ChargingSchedule
import com.aifleet.scheduler.domain.ScheduleStatus
import com.aifleet.scheduler.repository.ScheduleRepository
import com.aifleet.scheduler.service.ScheduleService
import com.aifleet.scheduler.service.ScheduleVersionService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.time.Instant
import java.util.UUID

class ScheduleServiceTest {

    private val repository = mock<ScheduleRepository>()
    private val versionService = mock<ScheduleVersionService>()

    private val service = ScheduleService(
        repository,
        versionService,
    )

    @Test
    fun `create generates active schedule with next version`() {
        val tenant = UUID.randomUUID()
        val vehicle = UUID.randomUUID()

        whenever(
            versionService.nextVersion(tenant, vehicle)
        ).thenReturn(3L)

        whenever(repository.save(any())).thenAnswer {
            it.arguments[0] as ChargingSchedule
        }

        val schedule = service.create(
            tenantId = tenant,
            vehicleId = vehicle,
            startAt = Instant.parse("2026-01-01T00:00:00Z"),
            endAt = Instant.parse("2026-01-01T02:00:00Z"),
            allocatedPowerKw = 50.0,
        )

        assertThat(schedule.version).isEqualTo(3L)
        assertThat(schedule.status).isEqualTo(ScheduleStatus.ACTIVE)
    }
}