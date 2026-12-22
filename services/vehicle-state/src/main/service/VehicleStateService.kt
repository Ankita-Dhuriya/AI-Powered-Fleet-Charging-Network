package com.aifleet.state.service

import com.aifleet.state.domain.VehicleState
import com.aifleet.state.redis.VehicleStateRedisRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class VehicleStateService(
    private val repository: VehicleStateRedisRepository
) {
    fun get(tenantId: UUID, vehicleId: UUID): VehicleState? =
        repository.find(tenantId, vehicleId)

    fun project(state: VehicleState): ProjectionResult {
        val existing = repository.find(state.tenantId, state.vehicleId)

        if (existing != null && !state.isNewerThan(existing)) {
            return ProjectionResult.STALE
        }

        repository.save(state)
        return ProjectionResult.UPDATED
    }

    enum class ProjectionResult {
        UPDATED,
        STALE
    }
}