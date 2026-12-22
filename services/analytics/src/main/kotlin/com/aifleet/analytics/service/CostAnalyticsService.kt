package com.aifleet.analytics.service

import com.aifleet.analytics.repository.AnalyticsRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Service
class CostAnalyticsService(
    private val repository: AnalyticsRepository
) {
    fun summary(
        tenantId: UUID,
        from: Instant,
        to: Instant
    ): CostAnalytics {
        require(from.isBefore(to)) { "from must be before to" }

        val result = repository.chargingCost(tenantId, from, to)

        return CostAnalytics(
            from = from,
            to = to,
            totalChargingCost = result.totalCost
        )
    }

    data class CostAnalytics(
        val from: Instant,
        val to: Instant,
        val totalChargingCost: BigDecimal
    )
}