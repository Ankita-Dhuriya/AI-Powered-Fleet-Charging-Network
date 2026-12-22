package com.aifleet.fleet.repository

import com.aifleet.fleet.domain.RouteRequirement
import org.springframework.data.jpa.repository.JpaRepository
import java.time.Instant

interface RouteRequirementRepository :
    JpaRepository<RouteRequirement, String> {

    fun findAllByTenantIdAndVehicleId(
        tenantId: String,
        vehicleId: String,
    ): List<RouteRequirement>

    fun findAllByTenantIdAndDepartureAtBetween(
        tenantId: String,
        from: Instant,
        to: Instant,
    ): List<RouteRequirement>
}