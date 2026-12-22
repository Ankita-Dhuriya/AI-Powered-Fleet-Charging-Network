package com.aifleet.scheduler

import com.aifleet.scheduler.domain.ChargingSchedule
import com.aifleet.scheduler.domain.ScheduleStatus
import com.aifleet.scheduler.repository.ScheduleRepository
import com.aifleet.scheduler.service.ScheduleReconciliationService
import org.assertj.core.api.Assertions.assertThat
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import java.time.Instant
import java.util.UUID

class ScheduleReconciliationServiceTest {

    private val repository = mock<ScheduleRepository>()
    private val service = ScheduleReconciliationService(repository)

    @Test
    fun `disconnecting vehicle cancels active schedule`() {
        val tenant = UUID.randomUUID()
        val vehicle = UUID.randomUUID()
        val schedule = schedule(tenant, vehicle)

        whenever(
            repository.findActiveByVehicle(tenant, vehicle)
        ).thenReturn(schedule)

        whenever(repository.save(any())).thenAnswer {
            it.arguments[0] as ChargingSchedule
        }

        val result = service.reconcileVehicle(
            tenantId = tenant,
            vehicleId = vehicle,
            vehicleConnected = false,
            availablePowerKw = 0.0,
        )

        assertThat(result?.status).isEqualTo(ScheduleStatus.CANCELLED)
        assertThat(result?.allocatedPowerKw).isEqualTo(0.0)
    }

    private fun schedule(
        tenant: UUID,
        vehicle: UUID,
    ) = ChargingSchedule(
        id = UUID.randomUUID(),
        tenantId = tenant,
        vehicleId = vehicle,
        version = 1,
        status = ScheduleStatus.ACTIVE,
        startAt = Instant.parse("2026-01-01T00:00:00Z"),
        endAt = Instant.parse("2026-01-01T02:00:00Z"),
        allocatedPowerKw = 100.0,
        createdAt = Instant.now(),
        updatedAt = Instant.now(),
    )
}