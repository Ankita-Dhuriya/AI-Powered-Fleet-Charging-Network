// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.security

import io.jsonwebtoken.Claims
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.UserDetails

data class SecurityPrincipal(
    val userId: String,
    val tenantId: String,
    val roles: Set<String>,
    val permissions: Set<String>,
) : UserDetails {

    override fun getAuthorities(): Collection<GrantedAuthority> {
        return permissions.map {
            SimpleGrantedAuthority("PERMISSION_$it")
        }
    }

    override fun getPassword(): String? = null

    override fun getUsername(): String = userId

    override fun isAccountNonExpired(): Boolean = true

    override fun isAccountNonLocked(): Boolean = true

    override fun isCredentialsNonExpired(): Boolean = true

    override fun isEnabled(): Boolean = true

    companion object {
        fun from(claims: Claims): SecurityPrincipal {
            val userId = claims.subject
                ?: error("JWT subject is required")

            val tenantId = claims["tenant_id"]
                ?.toString()
                ?: error("JWT tenant_id is required")

            val roles = readSet(claims["roles"])
            val permissions = readSet(
                claims["permissions"],
            )

            return SecurityPrincipal(
                userId = userId,
                tenantId = tenantId,
                roles = roles,
                permissions = permissions,
            )
        }

        private fun readSet(value: Any?): Set<String> {
            return when (value) {
                is Collection<*> ->
                    value.filterNotNull()
                        .map { it.toString() }
                        .toSet()

                is String ->
                    value.split(",")
                        .map(String::trim)
                        .filter(String::isNotBlank)
                        .toSet()

                null -> emptySet()

                else -> setOf(value.toString())
            }
        }
    }
}