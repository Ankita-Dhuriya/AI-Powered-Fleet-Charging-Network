package com.aifleet.analytics.controller

import com.aifleet.analytics.service.FleetAnalyticsService
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/analytics/fleets")
class FleetAnalyticsController(
    private val service: FleetAnalyticsService
) {
    @GetMapping("/{fleetId}")
    fun summary(
        @RequestHeader("X-Tenant-Id") tenantId: UUID,
        @PathVariable fleetId: UUID
    ): FleetAnalyticsService.FleetAnalytics =
        service.summary(tenantId, fleetId)
}