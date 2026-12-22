// TODO: Generate the complete implementation for this source file.

package com.aifleet.fleet.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(
    name = "vehicles",
    uniqueConstraints = [
        UniqueConstraint(
            name = "uk_vehicle_tenant_external_id",
            columnNames = ["tenant_id", "external_id"],
        ),
    ],
)
class Vehicle(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(name = "fleet_id", nullable = false)
    var fleetId: String,

    @Column(name = "depot_id")
    var depotId: String? = null,

    @Column(name = "battery_profile_id")
    var batteryProfileId: String? = null,

    @Column(name = "external_id", nullable = false, length = 100)
    var externalId: String,

    @Column(nullable = false, length = 150)
    var name: String,

    @Column(nullable = false, length = 50)
    var status: Status = Status.AVAILABLE,

    @Column(name = "current_soc_percent", nullable = false, precision = 5, scale = 2)
    var currentSocPercent: BigDecimal = BigDecimal("50.00"),

    @Column(name = "battery_capacity_kwh", nullable = false, precision = 12, scale = 3)
    var batteryCapacityKwh: BigDecimal,

    @Column(name = "maximum_charge_power_kw", nullable = false, precision = 10, scale = 3)
    var maximumChargePowerKw: BigDecimal,

    @Column(name = "odometer_km", nullable = false, precision = 14, scale = 3)
    var odometerKm: BigDecimal = BigDecimal.ZERO,

    @Column(name = "last_telemetry_at")
    var lastTelemetryAt: Instant? = null,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    enum class Status {
        AVAILABLE,
        IN_SERVICE,
        CHARGING,
        RESERVED,
        MAINTENANCE,
        OUT_OF_SERVICE,
    }

    @PreUpdate
    fun touch() {
        updatedAt = Instant.now()
    }
}