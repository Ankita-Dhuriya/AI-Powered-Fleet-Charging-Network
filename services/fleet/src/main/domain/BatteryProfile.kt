// TODO: Generate the complete implementation for this source file.

package com.aifleet.fleet.domain

import jakarta.persistence.*
import java.math.BigDecimal

@Entity
@Table(name = "battery_profiles")
class BatteryProfile(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    var id: String? = null,

    @Column(name = "tenant_id", nullable = false)
    var tenantId: String,

    @Column(name = "name", nullable = false, length = 100)
    var name: String,

    @Column(
        name = "capacity_kwh",
        nullable = false,
        precision = 12,
        scale = 3,
    )
    var capacityKwh: BigDecimal,

    @Column(
        name = "usable_capacity_kwh",
        nullable = false,
        precision = 12,
        scale = 3,
    )
    var usableCapacityKwh: BigDecimal,

    @Column(
        name = "minimum_soc_percent",
        nullable = false,
        precision = 5,
        scale = 2,
    )
    var minimumSocPercent: BigDecimal = BigDecimal("10.00"),

    @Column(
        name = "maximum_soc_percent",
        nullable = false,
        precision = 5,
        scale = 2,
    )
    var maximumSocPercent: BigDecimal = BigDecimal("100.00"),

    @Column(
        name = "maximum_charge_power_kw",
        nullable = false,
        precision = 10,
        scale = 3,
    )
    var maximumChargePowerKw: BigDecimal,
)