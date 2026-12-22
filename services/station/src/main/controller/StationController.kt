package com.aifleet.station.controller

import com.aifleet.station.domain.StationStatus
import com.aifleet.station.dto.CreateStationRequest
import com.aifleet.station.dto.StationResponse
import com.aifleet.station.service.StationAvailabilityService
import com.aifleet.station.service.StationService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/stations")
class StationController(
    private val stationService: StationService,
    private val availabilityService: StationAvailabilityService,
) {

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: CreateStationRequest,
    ): StationResponse =
        StationResponse.from(
            stationService.create(request)
        )

    @GetMapping("/{stationId}")
    fun get(
        @RequestParam tenantId: UUID,
        @PathVariable stationId: UUID,
    ): StationResponse =
        StationResponse.from(
            stationService.get(
                tenantId,
                stationId,
            )
        )

    @PatchMapping("/{stationId}/status")
    fun updateStatus(
        @RequestParam tenantId: UUID,
        @PathVariable stationId: UUID,
        @RequestParam status: StationStatus,
    ): StationResponse =
        StationResponse.from(
            stationService.updateStatus(
                tenantId,
                stationId,
                status,
            )
        )

    @GetMapping("/{stationId}/availability")
    fun availability(
        @RequestParam tenantId: UUID,
        @PathVariable stationId: UUID,
    ) =
        availabilityService.availability(
            tenantId,
            stationId,
        )
}