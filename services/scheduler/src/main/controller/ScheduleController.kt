package com.aifleet.scheduler.controller

import com.aifleet.scheduler.domain.ChargingRequirement
import com.aifleet.scheduler.service.ChargingRequirementService
import com.aifleet.scheduler.service.ScheduleService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotNull
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/api/v1")
class ScheduleController(
    private val requirementService: ChargingRequirementService,
    private val scheduleService: ScheduleService,
) {

    @PostMapping("/charging-requirements")
    @ResponseStatus(HttpStatus.CREATED)
    fun createRequirement(
        @Valid @RequestBody request: CreateRequirementRequest,
    ): ChargingRequirement =
        requirementService.create(
            ChargingRequirement(
                id = UUID.randomUUID(),
                tenantId = request.tenantId,
                vehicleId = request.vehicleId,
                requiredEnergyKwh = request.requiredEnergyKwh,
                minimumSocPercent = request.minimumSocPercent,
                targetSocPercent = request.targetSocPercent,
                earliestStart = request.earliestStart,
                deadline = request.deadline,
                priority = request.priority,
            )
        )

    @PostMapping("/schedules")
    @ResponseStatus(HttpStatus.CREATED)
    fun createSchedule(
        @Valid @RequestBody request: CreateScheduleRequest,
    ) =
        scheduleService.create(
            tenantId = request.tenantId,
            vehicleId = request.vehicleId,
            startAt = request.startAt,
            endAt = request.endAt,
            allocatedPowerKw = request.allocatedPowerKw,
        )

    @GetMapping("/schedules/{scheduleId}")
    fun getSchedule(
        @RequestParam tenantId: UUID,
        @PathVariable scheduleId: UUID,
    ) = scheduleService.get(tenantId, scheduleId)

    @DeleteMapping("/schedules/{scheduleId}")
    fun cancelSchedule(
        @RequestParam tenantId: UUID,
        @PathVariable scheduleId: UUID,
    ) = scheduleService.cancel(tenantId, scheduleId)
}

data class CreateRequirementRequest(
    @field:NotNull
    val tenantId: UUID,
    @field:NotNull
    val vehicleId: UUID,
    val requiredEnergyKwh: Double,
    val minimumSocPercent: Double,
    val targetSocPercent: Double,
    val earliestStart: Instant,
    val deadline: Instant,
    val priority: Int = 0,
)

data class CreateScheduleRequest(
    @field:NotNull
    val tenantId: UUID,
    @field:NotNull
    val vehicleId: UUID,
    val startAt: Instant,
    val endAt: Instant,
    val allocatedPowerKw: Double,
)