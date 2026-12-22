// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.repository

import com.aifleet.identity.domain.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional

interface UserRepository : JpaRepository<User, String> {

    fun findByTenantIdAndEmail(
        tenantId: String,
        email: String,
    ): Optional<User>

    fun findByEmail(
        email: String,
    ): Optional<User>
}