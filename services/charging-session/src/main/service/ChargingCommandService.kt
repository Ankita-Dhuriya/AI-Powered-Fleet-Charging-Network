package com.aifleet.charging.service

import com.aifleet.charging.adapter.ChargingStationClient
import com.aifleet.charging.domain.*
import com.aifleet.charging.repository.ChargingSessionRepository
import com.aifleet.charging.state.ChargingStateMachine
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

class CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
    message: String,
) : RuntimeException(message)

@Service
class ChargingCommandService(
    private val repository: ChargingSessionRepository,
    private val stateMachine: ChargingStateMachine,
    private val stationClient: ChargingStationClient,
) {

    @Transactional
    fun execute(
        tenantId: String,
        command: ChargingCommand,
    ): ChargingSession {
        val session = repository.findByTenantIdAndId(
            tenantId,
            command.sessionId,
        ) ?: throw CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
            command.sessionId,
        )

        return when (command.type) {
            ChargingCommandType.START ->
                start(session, command)

            ChargingCommandType.STOP ->
                stop(session, command)

            ChargingCommandType.PAUSE ->
                transition(
                    session,
                    ChargingSessionStatus.PAUSED,
                )

            ChargingCommandType.RESUME ->
                transition(
                    session,
                    ChargingSessionStatus.CHARGING,
                )
        }
    }

    private fun start(
        session: ChargingSession,
        command: ChargingCommand,
    ): ChargingSession {
        val starting = stateMachine.transition(
            session.status,
            ChargingSessionStatus.STARTING,
        )

        session.status = starting

        val result = stationClient.start(
            session.stationId,
            session.connectorId,
            command,
        )

        if (!result.accepted) {
            session.status = ChargingSessionStatus.FAILED
            session.failureReason = result.message
                ?: "Charging station rejected start command"
            return repository.save(session)
        }

        session.status = stateMachine.transition(
            session.status,
            ChargingSessionStatus.CHARGING,
        )

        if (session.startedAt == null) {
            session.startedAt = command.requestedAt
        }

        return repository.save(session)
    }

    private fun stop(
        session: ChargingSession,
        command: ChargingCommand,
    ): ChargingSession {
        val result = stationClient.stop(
            session.stationId,
            session.connectorId,
            command,
        )

        if (!result.accepted) {
            throw CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
                result.message ?: "Station rejected stop command",
            )
        }

        session.status = stateMachine.transition(
            session.status,
            ChargingSessionStatus.COMPLETING,
        )

        return repository.save(session)
    }

    private fun transition(
        session: ChargingSession,
        target: ChargingSessionStatus,
    ): ChargingSession {
        session.status = stateMachine.transition(
            session.status,
            target,
        )
        return repository.save(session)
    }
}