package com.aifleet.charging.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(
    name = "charging_sessions",
    indexes = [
        Index(
            name = "idx_charging_sessions_tenant_vehicle",
            columnList = "tenant_id,vehicle_id",
        ),
        Index(
            name = "idx_charging_sessions_status",
            columnList = "tenant_id,status",
        ),
    ],
)
class ChargingSession(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(name = "vehicle_id", nullable = false)
    var vehicleId: String,

    @Column(name = "station_id", nullable = false)
    var stationId: String,

    @Column(name = "connector_id", nullable = false)
    var connectorId: String,

    @Column(name = "requested_energy_kwh", nullable = false, precision = 12, scale = 3)
    var requestedEnergyKwh: BigDecimal,

    @Column(name = "delivered_energy_kwh", nullable = false, precision = 12, scale = 3)
    var deliveredEnergyKwh: BigDecimal = BigDecimal.ZERO,

    @Column(name = "target_soc_percent", precision = 5, scale = 2)
    var targetSocPercent: BigDecimal? = null,

    @Column(name = "initial_soc_percent", precision = 5, scale = 2)
    var initialSocPercent: BigDecimal? = null,

    @Column(name = "final_soc_percent", precision = 5, scale = 2)
    var finalSocPercent: BigDecimal? = null,

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    var status: ChargingSessionStatus =
        ChargingSessionStatus.CREATED,

    @Column(name = "started_at")
    var startedAt: Instant? = null,

    @Column(name = "completed_at")
    var completedAt: Instant? = null,

    @Column(name = "failure_reason")
    var failureReason: String? = null,

    @Column(name = "created_at", nullable = false)
    var createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now(),
) {
    @PreUpdate
    fun touch() {
        updatedAt = Instant.now()
    }
}