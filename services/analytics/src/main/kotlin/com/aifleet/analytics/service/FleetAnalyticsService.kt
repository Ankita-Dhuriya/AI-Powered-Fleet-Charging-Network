package com.aifleet.analytics.service

import com.aifleet.analytics.repository.AnalyticsRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class FleetAnalyticsService(
    private val repository: AnalyticsRepository
) {
    fun summary(tenantId: UUID, fleetId: UUID): FleetAnalytics {
        require(tenantId != UUID(0, 0))
        require(fleetId != UUID(0, 0))

        val summary = repository.fleetSummary(tenantId, fleetId)

        val utilization = if (summary.vehicleCount == 0L) {
            0.0
        } else {
            summary.activeVehicleCount.toDouble() / summary.vehicleCount
        }

        return FleetAnalytics(
            fleetId = fleetId,
            vehicleCount = summary.vehicleCount,
            activeVehicleCount = summary.activeVehicleCount,
            utilizationRatio = utilization
        )
    }

    data class FleetAnalytics(
        val fleetId: UUID,
        val vehicleCount: Long,
        val activeVehicleCount: Long,
        val utilizationRatio: Double
    )
}