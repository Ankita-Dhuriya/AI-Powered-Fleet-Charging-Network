package com.aifleet.charging.controller

import com.aifleet.charging.domain.*
import com.aifleet.charging.service.*
import jakarta.validation.Valid
import jakarta.validation.constraints.*
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.math.BigDecimal

data class CrpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
    @field:NotBlank
    val vehicleId: String,

    @field:NotBlank
    val stationId: String,

    @field:NotBlank
    val connectorId: String,

    @field:DecimalMin("0.001")
    val requestedEnergyKwh: BigDecimal,

    @field:DecimalMin("0.0")
    @field:DecimalMax("100.0")
    val targetSocPercent: BigDecimal? = null,

    @field:DecimalMin("0.0")
    @field:DecimalMax("100.0")
    val initialSocPercent: BigDecimal? = null,
)

@RestController
@RequestMapping("/api/v1/charging-sessions")
class ChargingSessionController(
    private val sessionService: ChargingSessionService,
    private val commandService: ChargingCommandService,
    private val completionService: ChargingCompletionService,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @Valid @RequestBody request: CrpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63,
    ): ChargingSession =
        sessionService.create(
            tenantId = tenantId,
            vehicleId = request.vehicleId,
            stationId = request.stationId,
            connectorId = request.connectorId,
            requestedEnergyKwh = request.requestedEnergyKwh,
            targetSocPercent = request.targetSocPercent,
            initialSocPercent = request.initialSocPercent,
        )

    @GetMapping("/{id}")
    fun get(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable id: String,
    ): ChargingSession =
        sessionService.get(tenantId, id)

    @GetMapping("/vehicles/{vehicleId}")
    fun forVehicle(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable vehicleId: String,
    ): List<ChargingSession> =
        sessionService.listForVehicle(
            tenantId,
            vehicleId,
        )

    @PostMapping("/{id}/commands")
    fun command(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable id: String,
        @Valid @RequestBody request: CommandRequest,
    ): ChargingSession =
        commandService.execute(
            tenantId,
            ChargingCommand(
                sessionId = id,
                commandId = request.commandId,
                type = request.type,
                requestedPowerKw = request.requestedPowerKw,
            ),
        )

    @PostMapping("/{id}/completion")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun complete(
        @RequestHeader("X-Tenant-Id") tenantId: String,
        @PathVariable id: String,
        @Valid @RequestBody request: CompletionRequest,
    ) {
        completionService.complete(
            tenantId,
            id,
            request.deliveredEnergyKwh,
            request.finalSocPercent,
        )
    }
}

data class CommandRequest(
    @field:NotBlank
    val commandId: String,
    val type: ChargingCommandType,
    @field:DecimalMin("0.0")
    val requestedPowerKw: BigDecimal? = null,
)

data class CompletionRequest(
    @field:DecimalMin("0.0")
    val deliveredEnergyKwh: BigDecimal,

    @field:DecimalMin("0.0")
    @field:DecimalMax("100.0")
    val finalSocPercent: BigDecimal? = null,
)