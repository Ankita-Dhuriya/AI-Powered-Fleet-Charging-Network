package com.aifleet.analytics.service

import com.aifleet.analytics.repository.AnalyticsRepository
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.math.RoundingMode
import java.time.Instant
import java.util.UUID

@Service
class EnergyAnalyticsService(
    private val repository: AnalyticsRepository
) {
    fun summary(
        tenantId: UUID,
        from: Instant,
        to: Instant
    ): EnergyAnalytics {
        require(from.isBefore(to)) { "from must be before to" }

        val result = repository.energy(tenantId, from, to)

        val averageSessionEnergy = if (result.chargingSessions == 0L) {
            BigDecimal.ZERO
        } else {
            result.energyKwh.divide(
                BigDecimal.valueOf(result.chargingSessions),
                4,
                RoundingMode.HALF_UP
            )
        }

        return EnergyAnalytics(
            from = from,
            to = to,
            energyKwh = result.energyKwh,
            chargingSessions = result.chargingSessions,
            averageSessionEnergyKwh = averageSessionEnergy
        )
    }

    data class EnergyAnalytics(
        val from: Instant,
        val to: Instant,
        val energyKwh: BigDecimal,
        val chargingSessions: Long,
        val averageSessionEnergyKwh: BigDecimal
    )
}