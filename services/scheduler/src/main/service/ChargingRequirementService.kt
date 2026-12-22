package com.aifleet.scheduler.service

import com.aifleet.scheduler.domain.ChargingRequirement
import com.aifleet.scheduler.repository.CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ChargingRequirementService(
    private val repository: CharpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63,
) {

    fun create(requirement: ChargingRequirement): ChargingRequirement =
        repository.save(requirement)

    fun get(
        tenantId: UUID,
        requirementId: UUID,
    ): ChargingRequirement =
        repository.findById(
            tenantId = tenantId,
            id = requirementId,
        ) ?: throw NoSuchElementException(
            "Charging requirement $requirementId was not found"
        )
}