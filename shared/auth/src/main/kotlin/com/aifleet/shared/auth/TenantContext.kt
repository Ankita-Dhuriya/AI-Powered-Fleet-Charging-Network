// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.auth

import java.util.UUID

/**
 * Request-scoped tenant context.
 *
 * This class deliberately uses a ThreadLocal rather than a global mutable
 * tenant identifier. Each request must establish and clear its own context.
 *
 * Services should prefer passing tenant IDs explicitly at domain boundaries.
 * TenantContext is intended for infrastructure concerns such as repository
 * filters, audit logging and request correlation.
 */
object TenantContext {

    private val context = ThreadLocal<Context?>()

    /**
     * Establishes a tenant context for the current thread.
     *
     * The returned handle must be closed by the caller. Kotlin's `use`
     * extension is recommended:
     *
     * TenantContext.with(tenantId, principalId) {
     *     // request processing
     * }
     */
    inline fun <T> with(
        tenantId: UUID,
        principalId: String? = null,
        block: () -> T
    ): T {
        val previous = context.get()

        context.set(
            Context(
                tenantId = tenantId,
                principalId = principalId
            )
        )

        return try {
            block()
        } finally {
            if (previous == null) {
                context.remove()
            } else {
                context.set(previous)
            }
        }
    }

    /**
     * Establishes context from validated JWT claims.
     */
    inline fun <T> with(
        claims: JwtClaims,
        block: () -> T
    ): T =
        with(
            tenantId = claims.tenantId,
            principalId = claims.subject,
            block = block
        )

    /**
     * Returns the current tenant or fails closed.
     */
    fun requireTenantId(): UUID =
        context.get()?.tenantId
            ?: throw TenantContextMissingException(
                "No tenant context is available for the current execution"
            )

    fun currentTenantId(): UUID? =
        context.get()?.tenantId

    fun currentPrincipalId(): String? =
        context.get()?.principalId

    fun isEstablished(): Boolean =
        context.get() != null

    /**
     * Returns a snapshot that can be propagated to another execution context.
     */
    fun snapshot(): Snapshot? =
        context.get()?.let {
            Snapshot(
                tenantId = it.tenantId,
                principalId = it.principalId
            )
        }

    /**
     * Runs work under an explicitly supplied snapshot.
     *
     * Useful when dispatching authenticated work to an executor. The caller
     * remains responsible for propagating only trusted, already validated
     * snapshots.
     */
    inline fun <T> withSnapshot(
        snapshot: Snapshot,
        block: () -> T
    ): T =
        with(
            tenantId = snapshot.tenantId,
            principalId = snapshot.principalId,
            block = block
        )

    fun clear() {
        context.remove()
    }

    data class Snapshot(
        val tenantId: UUID,
        val principalId: String?
    )

    private data class Context(
        val tenantId: UUID,
        val principalId: String?
    )
}

class TenantContextMissingException(
    message: String
) : IllegalStateException(message)