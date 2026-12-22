package com.aifleet.fleet.repository

import com.aifleet.fleet.domain.Depot
import org.springframework.data.jpa.repository.JpaRepository

interface DepotRepository : JpaRepository<Depot, String> {
    fun findAllByTenantId(tenantId: String): List<Depot>
    fun findAllByTenantIdAndFleetId(
        tenantId: String,
        fleetId: String,
    ): List<Depot>
}