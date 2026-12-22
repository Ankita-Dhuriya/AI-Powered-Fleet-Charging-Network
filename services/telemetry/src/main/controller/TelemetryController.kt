package com.aifleet.telemetry.controller

import com.aifleet.telemetry.dto.TelemetryRequest
import com.aifleet.telemetry.service.TelemetryIngestionService
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.net.URI

@RestController
@RequestMapping("/api/v1/telemetry")
class TelemetryController(
    private val ingestionService: TelemetryIngestionService
) {
    @PostMapping("/vehicles")
    fun ingest(
        @Valid @RequestBody request: TelemetryRequest
    ): ResponseEntity<Map<String, String>> {
        val result = ingestionService.ingest(request)

        return when (result) {
            TelemetryIngestionService.IngestionResult.ACCEPTED ->
                ResponseEntity
                    .created(URI.create("/api/v1/telemetry/vehicles/${request.eventId}"))
                    .body(mapOf("status" to "accepted"))

            TelemetryIngestionService.IngestionResult.DUPLICATE ->
                ResponseEntity.ok(mapOf("status" to "duplicate"))
        }
    }
}