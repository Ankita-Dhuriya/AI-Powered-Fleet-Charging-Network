package com.aifleet.fleet.repository

import com.aifleet.fleet.domain.Fleet
import org.springframework.data.jpa.repository.JpaRepository

interface FleetRepository : JpaRepository<Fleet, String> {
    fun findAllByTenantId(tenantId: String): List<Fleet>
    fun existsByTenantIdAndName(
        tenantId: String,
        name: String,
    ): Boolean
}