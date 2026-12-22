package com.aifleet.fleet.service

import com.aifleet.fleet.domain.Depot
import com.aifleet.fleet.repository.DepotRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal

class DepotNotFoundException(id: String) :
    RuntimeException("Depot not found: $id")

@Service
class DepotService(
    private val repository: DepotRepository,
) {

    @Transactional(readOnly = true)
    fun list(
        tenantId: String,
        fleetId: String?,
    ): List<Depot> =
        if (fleetId == null) {
            repository.findAllByTenantId(tenantId)
        } else {
            repository.findAllByTenantIdAndFleetId(
                tenantId,
                fleetId,
            )
        }

    @Transactional(readOnly = true)
    fun get(
        tenantId: String,
        id: String,
    ): Depot =
        repository.findById(id)
            .filter { it.tenantId == tenantId }
            .orElseThrow {
                DepotNotFoundException(id)
            }

    @Transactional
    fun create(
        tenantId: String,
        fleetId: String,
        name: String,
        latitude: BigDecimal,
        longitude: BigDecimal,
        maxGridPowerKw: BigDecimal,
        parkingCapacity: Int,
    ): Depot {
        require(latitude in BigDecimal("-90")..BigDecimal("90"))
        require(longitude in BigDecimal("-180")..BigDecimal("180"))
        require(maxGridPowerKw > BigDecimal.ZERO)
        require(parkingCapacity > 0)

        return repository.save(
            Depot(
                tenantId = tenantId,
                fleetId = fleetId,
                name = name.trim(),
                latitude = latitude,
                longitude = longitude,
                maxGridPowerKw = maxGridPowerKw,
                parkingCapacity = parkingCapacity,
            ),
        )
    }
}