package com.aifleet.scheduler.service

import com.aifleet.scheduler.domain.ChargingSchedule
import com.aifleet.scheduler.domain.ScheduleStatus
import com.aifleet.scheduler.repository.ScheduleRepository
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class ScheduleReconciliationService(
    private val scheduleRepository: ScheduleRepository,
) {

    private val logger = LoggerFactory.getLogger(javaClass)

    fun reconcileVehicle(
        tenantId: UUID,
        vehicleId: UUID,
        vehicleConnected: Boolean,
        availablePowerKw: Double,
    ): ChargingSchedule? {
        val schedule = scheduleRepository.findActiveByVehicle(
            tenantId = tenantId,
            vehicleId = vehicleId,
        ) ?: return null

        if (!vehicleConnected || availablePowerKw <= 0) {
            logger.warn(
                "Cancelling unusable schedule scheduleId={} vehicleId={}",
                schedule.id,
                vehicleId,
            )

            return scheduleRepository.save(
                schedule.copy(
                    status = ScheduleStatus.CANCELLED,
                    allocatedPowerKw = 0.0,
                    updatedAt = Instant.now(),
                )
            )
        }

        val effectivePower = minOf(
            schedule.allocatedPowerKw,
            availablePowerKw,
        )

        if (effectivePower == schedule.allocatedPowerKw) {
            return schedule
        }

        return scheduleRepository.save(
            schedule.copy(
                allocatedPowerKw = effectivePower,
                updatedAt = Instant.now(),
            )
        )
    }
}