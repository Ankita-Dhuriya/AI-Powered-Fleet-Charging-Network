package com.aifleet.station.controller

import com.aifleet.station.domain.ConnectorStatus
import com.aifleet.station.dto.ConnectorResponse
import com.aifleet.station.service.ConnectorService
import jakarta.validation.constraints.Positive
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/connectors")
class ConnectorController(
    private val connectorService: ConnectorService,
) {

    @GetMapping("/{connectorId}")
    fun get(
        @RequestParam tenantId: UUID,
        @PathVariable connectorId: UUID,
    ): ConnectorResponse =
        ConnectorResponse.from(
            connectorService.get(
                tenantId,
                connectorId,
            )
        )

    @PatchMapping("/{connectorId}/status")
    fun updateStatus(
        @RequestParam tenantId: UUID,
        @PathVariable connectorId: UUID,
        @RequestParam status: ConnectorStatus,
    ): ConnectorResponse =
        ConnectorResponse.from(
            connectorService.updateStatus(
                tenantId,
                connectorId,
                status,
            )
        )

    @PostMapping("/{connectorId}/start")
    fun start(
        @RequestParam tenantId: UUID,
        @PathVariable connectorId: UUID,
        @RequestParam @Positive powerKw: Double,
    ): ConnectorResponse =
        ConnectorResponse.from(
            connectorService.startCharging(
                tenantId,
                connectorId,
                powerKw,
            )
        )

    @PostMapping("/{connectorId}/stop")
    fun stop(
        @RequestParam tenantId: UUID,
        @PathVariable connectorId: UUID,
    ): ConnectorResponse =
        ConnectorResponse.from(
            connectorService.stopCharging(
                tenantId,
                connectorId,
            )
        )
}