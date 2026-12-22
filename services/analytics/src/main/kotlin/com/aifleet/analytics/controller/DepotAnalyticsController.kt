package com.aifleet.analytics.controller

import com.aifleet.analytics.repository.AnalyticsRepository
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/analytics/depots")
class DepotAnalyticsController(
    private val repository: AnalyticsRepository
) {
    @GetMapping("/{depotId}")
    fun summary(
        @RequestHeader("X-Tenant-Id") tenantId: UUID,
        @PathVariable depotId: UUID
    ): AnalyticsRepository.DepotSummary {
        require(tenantId != UUID(0, 0))
        require(depotId != UUID(0, 0))

        return repository.depotSummary(tenantId, depotId)
    }
}