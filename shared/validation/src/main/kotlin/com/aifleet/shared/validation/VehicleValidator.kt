// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.validation

import com.aifleet.shared.errors.ValidationException
import com.aifleet.shared.errors.ValidationViolation
import java.math.BigDecimal
import java.util.UUID

/**
 * Validates vehicle and battery operating parameters.
 */
class VehicleValidator {

    fun validateVehicle(
        fleetId: UUID,
        batteryCapacityKwh: BigDecimal,
        currentSocPercent: BigDecimal,
        maximumChargingPowerKw: BigDecimal,
        minimumOperatingSocPercent: BigDecimal = BigDecimal.ZERO
    ) {
        val violations = mutableListOf<ValidationViolation>()

        if (batteryCapacityKwh <= BigDecimal.ZERO) {
            violations += ValidationViolation(
                field = "batteryCapacityKwh",
                message = "Battery capacity must be greater than zero.",
                rejectedValue = batteryCapacityKwh
            )
        }

        addPercentageViolation(
            violations,
            "currentSocPercent",
            currentSocPercent
        )

        addPercentageViolation(
            violations,
            "minimumOperatingSocPercent",
            minimumOperatingSocPercent
        )

        if (currentSocPercent < minimumOperatingSocPercent) {
            violations += ValidationViolation(
                field = "currentSocPercent",
                message = "Current SOC cannot be below minimum operating SOC.",
                rejectedValue = currentSocPercent
            )
        }

        if (maximumChargingPowerKw <= BigDecimal.ZERO) {
            violations += ValidationViolation(
                field = "maximumChargingPowerKw",
                message = "Maximum charging power must be greater than zero.",
                rejectedValue = maximumChargingPowerKw
            )
        }

        if (maximumChargingPowerKw > MAX_VEHICLE_CHARGING_POWER_KW) {
            violations += ValidationViolation(
                field = "maximumChargingPowerKw",
                message = "Maximum vehicle charging power exceeds supported limits.",
                rejectedValue = maximumChargingPowerKw
            )
        }

        if (violations.isNotEmpty()) {
            throw ValidationException(
                message = "Vehicle validation failed for fleet $fleetId.",
                violations = violations
            )
        }
    }

    fun validateTelemetry(
        socPercent: BigDecimal,
        batteryTemperatureCelsius: BigDecimal,
        odometerKm: BigDecimal
    ) {
        val violations = mutableListOf<ValidationViolation>()

        addPercentageViolation(
            violations,
            "socPercent",
            socPercent
        )

        if (batteryTemperatureCelsius < MIN_BATTERY_TEMPERATURE_C ||
            batteryTemperatureCelsius > MAX_BATTERY_TEMPERATURE_C
        ) {
            violations += ValidationViolation(
                field = "batteryTemperatureCelsius",
                message = "Battery temperature is outside the supported range.",
                rejectedValue = batteryTemperatureCelsius
            )
        }

        if (odometerKm < BigDecimal.ZERO) {
            violations += ValidationViolation(
                field = "odometerKm",
                message = "Odometer reading cannot be negative.",
                rejectedValue = odometerKm
            )
        }

        if (violations.isNotEmpty()) {
            throw ValidationException(
                message = "Vehicle telemetry validation failed.",
                violations = violations
            )
        }
    }

    private fun addPercentageViolation(
        violations: MutableList<ValidationViolation>,
        field: String,
        value: BigDecimal
    ) {
        if (value < BigDecimal.ZERO || value > BigDecimal("100")) {
            violations += ValidationViolation(
                field = field,
                message = "$field must be between 0 and 100.",
                rejectedValue = value
            )
        }
    }

    companion object {
        private val MAX_VEHICLE_CHARGING_POWER_KW = BigDecimal("500")
        private val MIN_BATTERY_TEMPERATURE_C = BigDecimal("-40")
        private val MAX_BATTERY_TEMPERATURE_C = BigDecimal("100")
    }
}