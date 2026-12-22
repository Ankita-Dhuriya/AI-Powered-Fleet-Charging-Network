package com.aifleet.fleet.service

import com.aifleet.fleet.domain.Fleet
import com.aifleet.fleet.dto.CreateFleetRequest
import com.aifleet.fleet.repository.FleetRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

class FleetNotFoundException(id: String) :
    RuntimeException("Fleet not found: $id")

class DuplicateFleetException(name: String) :
    RuntimeException("Fleet already exists: $name")

@Service
class FleetService(
    private val repository: FleetRepository,
) {

    @Transactional(readOnly = true)
    fun list(tenantId: String): List<Fleet> =
        repository.findAllByTenantId(tenantId)

    @Transactional(readOnly = true)
    fun get(tenantId: String, id: String): Fleet =
        repository.findById(id)
            .filter { it.tenantId == tenantId }
            .orElseThrow {
                FleetNotFoundException(id)
            }

    @Transactional
    fun create(
        tenantId: String,
        request: CreateFleetRequest,
    ): Fleet {
        val name = request.name.trim()

        if (repository.existsByTenantIdAndName(tenantId, name)) {
            throw DuplicateFleetException(name)
        }

        return repository.save(
            Fleet(
                tenantId = tenantId,
                name = name,
                description = request.description?.trim(),
            ),
        )
    }
}