// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.tracing

import io.opentelemetry.api.trace.Span
import io.opentelemetry.api.trace.SpanKind
import io.opentelemetry.api.trace.StatusCode
import io.opentelemetry.api.trace.Tracer
import java.util.UUID

/**
 * Convenience abstraction around OpenTelemetry spans.
 */
class TraceContext(
    private val tracer: Tracer
) {

    fun <T> trace(
        operationName: String,
        kind: SpanKind = SpanKind.INTERNAL,
        attributes: Map<String, String> = emptyMap(),
        block: (Span) -> T
    ): T {
        require(operationName.isNotBlank())

        val span = tracer.spanBuilder(operationName)
            .setSpanKind(kind)
            .startSpan()

        attributes.forEach { (key, value) ->
            span.setAttribute(key, value)
        }

        return try {
            block(span).also {
                span.setStatus(StatusCode.OK)
            }
        } catch (exception: Throwable) {
            span.recordException(exception)
            span.setStatus(
                StatusCode.ERROR,
                exception.message ?: exception::class.java.simpleName
            )
            throw exception
        } finally {
            span.end()
        }
    }

    fun addDomainAttributes(
        span: Span,
        tenantId: UUID,
        correlationId: UUID,
        aggregateType: String? = null,
        aggregateId: UUID? = null
    ) {
        span.setAttribute("tenant.id", tenantId.toString())
        span.setAttribute("correlation.id", correlationId.toString())

        aggregateType?.let {
            span.setAttribute("aggregate.type", it)
        }

        aggregateId?.let {
            span.setAttribute("aggregate.id", it.toString())
        }
    }

    fun currentSpan(): Span =
        Span.current()
}