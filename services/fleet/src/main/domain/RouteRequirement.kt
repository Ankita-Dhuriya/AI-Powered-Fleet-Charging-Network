// TODO: Generate the complete implementation for this source file.

package com.aifleet.fleet.domain

import jakarta.persistence.*
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "route_requirements")
class RouteRequirement(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(name = "vehicle_id", nullable = false)
    var vehicleId: String,

    @Column(name = "route_id", nullable = false, length = 100)
    var routeId: String,

    @Column(name = "departure_at", nullable = false)
    var departureAt: Instant,

    @Column(name = "arrival_deadline", nullable = false)
    var arrivalDeadline: Instant,

    @Column(name = "required_soc_percent", nullable = false, precision = 5, scale = 2)
    var requiredSocPercent: BigDecimal,

    @Column(name = "estimated_energy_kwh", nullable = false, precision = 12, scale = 3)
    var estimatedEnergyKwh: BigDecimal,

    @Column(nullable = false)
    var priority: Int = 50,
)