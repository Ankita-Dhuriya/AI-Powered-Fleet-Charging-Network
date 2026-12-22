package com.aifleet.charging

import com.aifleet.charging.domain.ChargingSessionStatus
import com.aifleet.charging.state.ChargingStateMachine
import com.aifleet.charging.state.InvalidChargingTransitionException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test

class ChargingStateMachineTest {

    private val machine = ChargingStateMachine()

    @Test
    fun `allows created to starting`() {
        assertEquals(
            ChargingSessionStatus.STARTING,
            machine.transition(
                ChargingSessionStatus.CREATED,
                ChargingSessionStatus.STARTING,
            ),
        )
    }

    @Test
    fun `rejects completed to charging`() {
        assertThrows(
            InvalidChargingTransitionException::class.java,
        ) {
            machine.transition(
                ChargingSessionStatus.COMPLETED,
                ChargingSessionStatus.CHARGING,
            )
        }
    }
}