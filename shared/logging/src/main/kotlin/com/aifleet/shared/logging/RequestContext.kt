// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.logging

import java.util.UUID

/**
 * Request-scoped logging context.
 *
 * ThreadLocal is intentionally encapsulated here. Application code should use
 * withContext() instead of directly manipulating thread-local state.
 */
object RequestContext {

    private val context = ThreadLocal<Context?>()

    fun current(): Context? =
        context.get()

    fun require(): Context =
        current()
            ?: throw IllegalStateException("Request logging context has not been established")

    fun withContext(
        correlationId: CorrelationId,
        tenantId: UUID?,
        principalId: UUID?,
        traceId: String?,
        spanId: String?,
        block: () -> Unit
    ) {
        val previous = context.get()

        context.set(
            Context(
                correlationId = correlationId,
                tenantId = tenantId,
                principalId = principalId,
                traceId = traceId,
                spanId = spanId
            )
        )

        try {
            block()
        } finally {
            if (previous == null) {
                context.remove()
            } else {
                context.set(previous)
            }
        }
    }

    fun clear() {
        context.remove()
    }

    data class Context(
        val correlationId: CorrelationId,
        val tenantId: UUID?,
        val principalId: UUID?,
        val traceId: String?,
        val spanId: String?
    )
}