package com.aifleet.fleet.repository

import com.aifleet.fleet.domain.Vehicle
import org.springframework.data.jpa.repository.JpaRepository

interface VehicleRepository : JpaRepository<Vehicle, String> {

    fun findByTenantIdAndId(
        tenantId: String,
        id: String,
    ): Vehicle?

    fun findAllByTenantId(
        tenantId: String,
    ): List<Vehicle>

    fun findAllByTenantIdAndFleetId(
        tenantId: String,
        fleetId: String,
    ): List<Vehicle>

    fun existsByTenantIdAndExternalId(
        tenantId: String,
        externalId: String,
    ): Boolean
}