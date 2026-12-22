package com.aifleet.charging.service

import com.aifleet.charging.domain.ChargingSessionStatus
import com.aifleet.charging.repository.ChargingSessionRepository
import com.aifleet.charging.state.ChargingStateMachine
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Clock
import java.time.Instant

@Service
class ChargingCompletionService(
    private val repository: ChargingSessionRepository,
    private val stateMachine: ChargingStateMachine,
    private val clock: Clock = Clock.systemUTC(),
) {

    @Transactional
    fun complete(
        tenantId: String,
        sessionId: String,
        deliveredEnergyKwh: BigDecimal,
        finalSocPercent: BigDecimal?,
    ) {
        require(deliveredEnergyKwh >= BigDecimal.ZERO)

        finalSocPercent?.let {
            require(it in BigDecimal.ZERO..BigDecimal("100"))
        }

        val session = repository.findByTenantIdAndId(
            tenantId,
            sessionId,
        ) ?: throw CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
            sessionId,
        )

        session.status = stateMachine.transition(
            session.status,
            ChargingSessionStatus.COMPLETED,
        )

        session.deliveredEnergyKwh = deliveredEnergyKwh
        session.finalSocPercent = finalSocPercent
        session.completedAt = Instant.now(clock)

        repository.save(session)
    }
}