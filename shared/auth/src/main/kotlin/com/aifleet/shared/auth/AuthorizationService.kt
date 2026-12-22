// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.auth

import java.util.UUID

/**
 * Performs application-level authorization after authentication has succeeded.
 *
 * Authentication answers "who is this principal?"
 * Authorization answers "is this principal allowed to perform this operation?"
 *
 * Tenant membership is deliberately checked independently from permissions so
 * that possessing a permission can never implicitly grant access to another
 * tenant.
 */
class AuthorizationService {

    /**
     * Checks whether the authenticated principal has the requested permission
     * within the supplied tenant.
     *
     * @throws AuthorizationException when authorization fails.
     */
    fun authorize(
        claims: JwtClaims,
        requiredPermission: Permission,
        tenantId: UUID
    ) {
        requireTenantAccess(claims, tenantId)

        if (!claims.hasPermission(requiredPermission)) {
            throw AuthorizationException(
                "Principal '${claims.subject}' does not have permission '${requiredPermission.value}'"
            )
        }
    }

    /**
     * Checks whether the authenticated principal has at least one of the
     * supplied permissions.
     */
    fun authorizeAny(
        claims: JwtClaims,
        requiredPermissions: Set<Permission>,
        tenantId: UUID
    ) {
        require(requiredPermissions.isNotEmpty()) {
            "At least one permission must be supplied"
        }

        requireTenantAccess(claims, tenantId)

        if (requiredPermissions.none(claims::hasPermission)) {
            throw AuthorizationException(
                "Principal '${claims.subject}' does not have any required permission: " +
                    requiredPermissions.joinToString { it.value }
            )
        }
    }

    /**
     * Checks whether the principal has every supplied permission.
     */
    fun authorizeAll(
        claims: JwtClaims,
        requiredPermissions: Set<Permission>,
        tenantId: UUID
    ) {
        requireTenantAccess(claims, tenantId)

        val missingPermissions = requiredPermissions
            .filterNot(claims::hasPermission)

        if (missingPermissions.isNotEmpty()) {
            throw AuthorizationException(
                "Principal '${claims.subject}' is missing required permissions: " +
                    missingPermissions.joinToString { it.value }
            )
        }
    }

    /**
     * Allows a system principal to operate across tenants only when the JWT
     * explicitly carries the SYSTEM scope.
     *
     * Normal tenant principals must always belong to the requested tenant.
     */
    fun requireTenantAccess(
        claims: JwtClaims,
        tenantId: UUID
    ) {
        if (claims.tenantId == tenantId) {
            return
        }

        if (claims.hasScope(AuthScope.SYSTEM)) {
            return
        }

        throw AuthorizationException(
            "Principal '${claims.subject}' is not authorized for tenant '$tenantId'"
        )
    }

    /**
     * Resolves the effective tenant for a request.
     *
     * A caller may not override a tenant embedded in a normal user token.
     * System principals may explicitly select another tenant.
     */
    fun resolveTenant(
        claims: JwtClaims,
        requestedTenantId: UUID?
    ): UUID {
        if (requestedTenantId == null) {
            return claims.tenantId
        }

        requireTenantAccess(claims, requestedTenantId)
        return requestedTenantId
    }
}

enum class AuthScope(val value: String) {
    SYSTEM("system")
}

class AuthorizationException(
    message: String
) : RuntimeException(message)