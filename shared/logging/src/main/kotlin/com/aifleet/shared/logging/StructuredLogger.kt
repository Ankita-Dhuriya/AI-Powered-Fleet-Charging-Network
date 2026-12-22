// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.logging

import org.slf4j.Logger
import org.slf4j.LoggerFactory
import java.time.Instant

/**
 * Structured application logger.
 *
 * Fields are emitted as SLF4J key/value pairs so the configured logging
 * backend can serialize them into JSON without requiring business services to
 * know the concrete logging implementation.
 */
class StructuredLogger private constructor(
    private val logger: Logger
) {

    fun info(
        message: String,
        fields: Map<String, Any?> = emptyMap()
    ) {
        log(logger::info, message, fields)
    }

    fun warn(
        message: String,
        fields: Map<String, Any?> = emptyMap()
    ) {
        log(logger::warn, message, fields)
    }

    fun debug(
        message: String,
        fields: Map<String, Any?> = emptyMap()
    ) {
        log(logger::debug, message, fields)
    }

    fun error(
        message: String,
        throwable: Throwable? = null,
        fields: Map<String, Any?> = emptyMap()
    ) {
        val enriched = baseFields() + SensitiveDataFilter.filter(fields)

        if (throwable == null) {
            logger.atError()
                .setMessage(message)
                .addKeyValue("fields", enriched)
                .log()
        } else {
            logger.atError()
                .setCause(throwable)
                .setMessage(message)
                .addKeyValue("fields", enriched)
                .log()
        }
    }

    private fun log(
        operation: (String, Any?) -> Unit,
        message: String,
        fields: Map<String, Any?>
    ) {
        if (!logger.isInfoEnabled) {
            return
        }

        operation(
            message,
            baseFields() + SensitiveDataFilter.filter(fields)
        )
    }

    private fun baseFields(): Map<String, Any?> {
        val context = RequestContext.current()

        return buildMap {
            put("timestamp", Instant.now().toString())
            put("correlationId", context?.correlationId?.value)

            context?.tenantId?.let { put("tenantId", it) }
            context?.principalId?.let { put("principalId", it) }
            context?.traceId?.let { put("traceId", it) }
            context?.spanId?.let { put("spanId", it) }
        }
    }

    companion object {
        fun get(clazz: Class<*>): StructuredLogger =
            StructuredLogger(LoggerFactory.getLogger(clazz))

        inline fun <reified T> get(): StructuredLogger =
            get(T::class.java)
    }
}