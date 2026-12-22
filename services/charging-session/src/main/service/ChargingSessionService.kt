package com.aifleet.charging.service

import com.aifleet.charging.domain.ChargingSession
import com.aifleet.charging.domain.ChargingSessionStatus
import com.aifleet.charging.repository.ChargingSessionRepository
import com.aifleet.charging.state.ChargingStateMachine
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

class CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(id: String) :
    RuntimeException("Charging session not found: $id")

@Service
class ChargingSessionService(
    private val repository: ChargingSessionRepository,
    private val stateMachine: ChargingStateMachine,
) {

    @Transactional(readOnly = true)
    fun get(
        tenantId: String,
        id: String,
    ): ChargingSession =
        repository.findByTenantIdAndId(tenantId, id)
            ?: throw CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(id)

    @Transactional(readOnly = true)
    fun listForVehicle(
        tenantId: String,
        vehicleId: String,
    ): List<ChargingSession> =
        repository.findAllByTenantIdAndVehicleId(
            tenantId,
            vehicleId,
        )

    @Transactional
    fun create(
        tenantId: String,
        vehicleId: String,
        stationId: String,
        connectorId: String,
        requestedEnergyKwh: BigDecimal,
        targetSocPercent: BigDecimal?,
        initialSocPercent: BigDecimal?,
    ): ChargingSession {
        require(requestedEnergyKwh > BigDecimal.ZERO)

        targetSocPercent?.let {
            require(it in BigDecimal.ZERO..BigDecimal("100"))
        }

        initialSocPercent?.let {
            require(it in BigDecimal.ZERO..BigDecimal("100"))
        }

        return repository.save(
            ChargingSession(
                tenantId = tenantId,
                vehicleId = vehicleId,
                stationId = stationId,
                connectorId = connectorId,
                requestedEnergyKwh = requestedEnergyKwh,
                targetSocPercent = targetSocPercent,
                initialSocPercent = initialSocPercent,
            ),
        )
    }

    @Transactional
    fun transition(
        tenantId: String,
        id: String,
        target: ChargingSessionStatus,
    ): ChargingSession {
        val session = get(tenantId, id)

        session.status = stateMachine.transition(
            session.status,
            target,
        )

        return repository.save(session)
    }
}