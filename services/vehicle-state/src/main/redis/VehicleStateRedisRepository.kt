package com.aifleet.state.redis

import com.aifleet.state.domain.VehicleState
import org.springframework.data.redis.core.StringRedisTemplate
import org.springframework.stereotype.Repository
import java.time.Duration
import java.util.UUID

@Repository
class VehicleStateRedisRepository(
    private val redis: StringRedisTemplate,
    private val mapper: RedisStateMapper
) {
    private val ttl = Duration.ofHours(24)

    fun save(state: VehicleState) {
        val key = key(state.tenantId, state.vehicleId)
        redis.opsForValue().set(key, mapper.serialize(state), ttl)
    }

    fun find(tenantId: UUID, vehicleId: UUID): VehicleState? =
        redis.opsForValue().get(key(tenantId, vehicleId))?.let(mapper::deserialize)

    fun delete(tenantId: UUID, vehicleId: UUID) {
        redis.delete(key(tenantId, vehicleId))
    }

    private fun key(tenantId: UUID, vehicleId: UUID) =
        "vehicle-state:$tenantId:$vehicleId"
}