package com.aifleet.analytics.controller

import com.aifleet.analytics.service.CostAnalyticsService
import com.aifleet.analytics.service.EnergyAnalyticsService
import org.springframework.format.annotation.DateTimeFormat
import org.springframework.web.bind.annotation.*
import java.time.Instant
import java.util.UUID

@RestController
@RequestMapping("/api/v1/analytics/energy")
class EnergyAnalyticsController(
    private val energyService: EnergyAnalyticsService,
    private val costService: CostAnalyticsService
) {
    @GetMapping
    fun energy(
        @RequestHeader("X-Tenant-Id") tenantId: UUID,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) from: Instant,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) to: Instant
    ): EnergyAnalyticsService.EnergyAnalytics =
        energyService.summary(tenantId, from, to)

    @GetMapping("/cost")
    fun cost(
        @RequestHeader("X-Tenant-Id") tenantId: UUID,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) from: Instant,
        @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) to: Instant
    ): CostAnalyticsService.CostAnalytics =
        costService.summary(tenantId, from, to)
}