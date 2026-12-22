package com.aifleet.telemetry.service

import com.aifleet.telemetry.domain.BatteryTelemetry
import com.aifleet.telemetry.domain.ChargingTelemetry
import com.aifleet.telemetry.domain.VehicleTelemetry
import com.aifleet.telemetry.dto.TelemetryRequest
import com.aifleet.telemetry.kafka.TelemetryKafkaProducer
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class TelemetryIngestionService(
    private val validationService: TelemetryValidationService,
    private val deduplicationService: TelemetryDeduplicationService,
    private val producer: TelemetryKafkaProducer
) {
    fun ingest(request: TelemetryRequest): IngestionResult {
        val telemetry = toDomain(request)

        validationService.validate(telemetry)

        if (!deduplicationService.markIfNew(telemetry.eventId)) {
            return IngestionResult.DUPLICATE
        }

        producer.publish(telemetry)

        return IngestionResult.ACCEPTED
    }

    private fun toDomain(request: TelemetryRequest): VehicleTelemetry {
        val timestamp = requireNotNull(request.timestamp)
        val tenantId = requireNotNull(request.tenantId)
        val vehicleId = requireNotNull(request.vehicleId)
        val eventId = requireNotNull(request.eventId)

        return VehicleTelemetry(
            eventId = eventId,
            tenantId = tenantId,
            vehicleId = vehicleId,
            timestamp = timestamp,
            latitude = request.latitude,
            longitude = request.longitude,
            speedKph = request.speedKph,
            odometerKm = request.odometerKm,
            battery = request.battery?.let {
                BatteryTelemetry(
                    batteryId = it.batteryId,
                    stateOfChargePercent = it.stateOfChargePercent,
                    stateOfHealthPercent = it.stateOfHealthPercent,
                    voltage = it.voltage,
                    currentAmps = it.currentAmps,
                    temperatureCelsius = it.temperatureCelsius,
                    timestamp = timestamp
                )
            },
            charging = request.charging?.let {
                ChargingTelemetry(
                    chargingSessionId = it.chargingSessionId,
                    powerKw = it.powerKw,
                    energyDeliveredKwh = it.energyDeliveredKwh,
                    chargingStatus = ChargingTelemetry.ChargingStatus.valueOf(
                        it.chargingStatus.uppercase()
                    ),
                    timestamp = timestamp
                )
            },
            metadata = request.metadata.toMap()
        )
    }

    enum class IngestionResult {
        ACCEPTED,
        DUPLICATE
    }
}