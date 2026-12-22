package com.aifleet.telemetry.service

import com.aifleet.telemetry.domain.VehicleTelemetry
import org.springframework.stereotype.Service
import java.math.BigDecimal
import java.time.Clock
import java.time.Duration

@Service
class TelemetryValidationService(
    private val clock: Clock = Clock.systemUTC()
) {
    private val maximumFutureSkew = Duration.ofMinutes(2)
    private val maximumHistoricalAge = Duration.ofDays(7)

    fun validate(telemetry: VehicleTelemetry) {
        val now = clock.instant()

        require(!telemetry.timestamp.isAfter(now.plus(maximumFutureSkew))) {
            "Telemetry timestamp is too far in the future"
        }

        require(!telemetry.timestamp.isBefore(now.minus(maximumHistoricalAge))) {
            "Telemetry timestamp is too old"
        }

        telemetry.latitude?.let {
            require(it >= BigDecimal("-90") && it <= BigDecimal("90"))
        }

        telemetry.longitude?.let {
            require(it >= BigDecimal("-180") && it <= BigDecimal("180"))
        }
    }
}