// TODO: Generate the complete implementation for this source file.

package com.aifleet.fleet.domain

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "depots")
class Depot(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(name = "fleet_id", nullable = false)
    var fleetId: String,

    @Column(nullable = false, length = 150)
    var name: String,

    @Column(name = "latitude", nullable = false, precision = 9, scale = 6)
    var latitude: BigDecimal,

    @Column(name = "longitude", nullable = false, precision = 9, scale = 6)
    var longitude: BigDecimal,

    @Column(name = "max_grid_power_kw", nullable = false, precision = 12, scale = 3)
    var maxGridPowerKw: BigDecimal,

    @Column(name = "parking_capacity", nullable = false)
    var parkingCapacity: Int,

    @Column(nullable = false, length = 30)
    @Enumerated(EnumType.STRING)
    var status: Status = Status.ACTIVE,
) {
    enum class Status {
        ACTIVE,
        MAINTENANCE,
        INACTIVE,
    }
}