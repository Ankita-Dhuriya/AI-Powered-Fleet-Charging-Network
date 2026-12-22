package com.aifleet.state.redis

import com.aifleet.state.domain.*
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.stereotype.Component

@Component
class RedisStateMapper(
    private val objectMapper: ObjectMapper
) {
    fun serialize(state: VehicleState): String =
        objectMapper.writeValueAsString(state)

    fun deserialize(value: String): VehicleState =
        objectMapper.readValue(value, VehicleState::class.java)
}