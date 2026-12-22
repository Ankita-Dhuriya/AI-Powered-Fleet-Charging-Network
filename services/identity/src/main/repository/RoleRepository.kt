// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.repository

import com.aifleet.identity.domain.Role
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface RoleRepository : JpaRepository<Role, String> {

    fun findByTenantIdAndName(
        tenantId: String,
        name: String,
    ): Optional<Role>

    fun findAllByTenantId(
        tenantId: String,
    ): List<Role>
}