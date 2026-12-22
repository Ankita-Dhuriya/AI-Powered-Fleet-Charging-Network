package com.aifleet.scheduler.service

import com.aifleet.scheduler.domain.ChargingSchedule
import com.aifleet.scheduler.domain.ScheduleStatus
import com.aifleet.scheduler.repository.ScheduleRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class ScheduleService(
    private val repository: ScheduleRepository,
    private val versionService: ScheduleVersionService,
) {

    @Transactional
    fun create(
        tenantId: UUID,
        vehicleId: UUID,
        startAt: Instant,
        endAt: Instant,
        allocatedPowerKw: Double,
    ): ChargingSchedule {
        require(endAt.isAfter(startAt)) {
            "Schedule end must be after start"
        }

        require(allocatedPowerKw >= 0) {
            "Allocated power cannot be negative"
        }

        val version = versionService.nextVersion(
            tenantId = tenantId,
            vehicleId = vehicleId,
        )

        val now = Instant.now()

        val schedule = ChargingSchedule(
            id = UUID.randomUUID(),
            tenantId = tenantId,
            vehicleId = vehicleId,
            version = version,
            status = ScheduleStatus.ACTIVE,
            startAt = startAt,
            endAt = endAt,
            allocatedPowerKw = allocatedPowerKw,
            createdAt = now,
            updatedAt = now,
        )

        return repository.save(schedule)
    }

    fun get(
        tenantId: UUID,
        scheduleId: UUID,
    ): ChargingSchedule =
        repository.findById(
            tenantId = tenantId,
            id = scheduleId,
        ) ?: throw NoSuchElementException(
            "Schedule $scheduleId was not found"
        )

    @Transactional
    fun cancel(
        tenantId: UUID,
        scheduleId: UUID,
    ): ChargingSchedule {
        val current = get(tenantId, scheduleId)

        return repository.save(
            current.copy(
                status = ScheduleStatus.CANCELLED,
                updatedAt = Instant.now(),
            )
        )
    }
}