package com.aifleet.fleet.service

import com.aifleet.fleet.domain.RouteRequirement
import com.aifleet.fleet.repository.RouteRequirementRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.time.Instant

class RouteRequirementNotFoundException(id: String) :
    RuntimeException("Route requirement not found: $id")

@Service
class RouteRequirementService(
    private val repository: RouteRequirementRepository,
) {

    @Transactional(readOnly = true)
    fun forVehicle(
        tenantId: String,
        vehicleId: String,
    ): List<RouteRequirement> =
        repository.findAllByTenantIdAndVehicleId(
            tenantId,
            vehicleId,
        )

    @Transactional
    fun create(
        tenantId: String,
        vehicleId: String,
        routeId: String,
        departureAt: Instant,
        arrivalDeadline: Instant,
        requiredSocPercent: BigDecimal,
        estimatedEnergyKwh: BigDecimal,
        priority: Int,
    ): RouteRequirement {
        require(arrivalDeadline.isAfter(departureAt))
        require(requiredSocPercent in BigDecimal.ZERO..BigDecimal("100"))
        require(estimatedEnergyKwh > BigDecimal.ZERO)
        require(priority in 1..100)

        return repository.save(
            RouteRequirement(
                tenantId = tenantId,
                vehicleId = vehicleId,
                routeId = routeId.trim(),
                departureAt = departureAt,
                arrivalDeadline = arrivalDeadline,
                requiredSocPercent = requiredSocPercent,
                estimatedEnergyKwh = estimatedEnergyKwh,
                priority = priority,
            ),
        )
    }
}