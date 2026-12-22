package com.aifleet.charging.state

import com.aifleet.charging.domain.ChargingSessionStatus
import org.springframework.stereotype.Component

class InvalidChargingTransitionException(
    from: ChargingSessionStatus,
    to: ChargingSessionStatus,
) : IllegalStateException(
    "Invalid charging transition: $from -> $to",
)

@Component
class ChargingStateMachine {

    private val transitions = mapOf(
        ChargingSessionStatus.CREATED to setOf(
            ChargingSessionStatus.STARTING,
            ChargingSessionStatus.CANCELLED,
        ),
        ChargingSessionStatus.STARTING to setOf(
            ChargingSessionStatus.CHARGING,
            ChargingSessionStatus.FAILED,
            ChargingSessionStatus.CANCELLED,
        ),
        ChargingSessionStatus.CHARGING to setOf(
            ChargingSessionStatus.PAUSED,
            ChargingSessionStatus.COMPLETING,
            ChargingSessionStatus.FAILED,
            ChargingSessionStatus.CANCELLED,
        ),
        ChargingSessionStatus.PAUSED to setOf(
            ChargingSessionStatus.CHARGING,
            ChargingSessionStatus.CANCELLED,
            ChargingSessionStatus.FAILED,
        ),
        ChargingSessionStatus.COMPLETING to setOf(
            ChargingSessionStatus.COMPLETED,
            ChargingSessionStatus.FAILED,
        ),
        ChargingSessionStatus.COMPLETED to emptySet(),
        ChargingSessionStatus.FAILED to emptySet(),
        ChargingSessionStatus.CANCELLED to emptySet(),
    )

    fun transition(
        current: ChargingSessionStatus,
        target: ChargingSessionStatus,
    ): ChargingSessionStatus {
        if (target !in transitions[current].orEmpty()) {
            throw InvalidChargingTransitionException(
                current,
                target,
            )
        }

        return target
    }
}