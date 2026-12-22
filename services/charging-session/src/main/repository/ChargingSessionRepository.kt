package com.aifleet.charging.repository

import com.aifleet.charging.domain.ChargingSession
import com.aifleet.charging.domain.ChargingSessionStatus
import org.springframework.data.jpa.repository.JpaRepository

interface ChargingSessionRepository :
    JpaRepository<ChargingSession, String> {

    fun findByTenantIdAndId(
        tenantId: String,
        id: String,
    ): ChargingSession?

    fun findAllByTenantIdAndVehicleId(
        tenantId: String,
        vehicleId: String,
    ): List<ChargingSession>

    fun findAllByTenantIdAndStatus(
        tenantId: String,
        status: ChargingSessionStatus,
    ): List<ChargingSession>
}