// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.tracing

import io.opentelemetry.api.OpenTelemetry
import io.opentelemetry.context.Context
import io.opentelemetry.context.propagation.TextMapGetter
import io.opentelemetry.context.propagation.TextMapSetter
import io.opentelemetry.context.propagation.TextMapPropagator

/**
 * Propagates W3C trace context across HTTP/Kafka-style string header maps.
 */
class TracePropagation(
    openTelemetry: OpenTelemetry
) {

    private val propagator: TextMapPropagator =
        openTelemetry.propagators.textMapPropagator

    fun inject(
        carrier: MutableMap<String, String>,
        context: Context = Context.current()
    ) {
        propagator.inject(
            context,
            carrier,
            MapSetter
        )
    }

    fun extract(
        carrier: Map<String, String>,
        context: Context = Context.current()
    ): Context =
        propagator.extract(
            context,
            carrier,
            MapGetter
        )

    private object MapSetter : TextMapSetter<MutableMap<String, String>> {
        override fun set(
            carrier: MutableMap<String, String>?,
            key: String,
            value: String
        ) {
            carrier?.set(key, value)
        }
    }

    private object MapGetter : TextMapGetter<Map<String, String>> {

        override fun keys(
            carrier: Map<String, String>
        ): Iterable<String> =
            carrier.keys

        override fun get(
            carrier: Map<String, String>?,
            key: String
        ): String? =
            carrier?.entries
                ?.firstOrNull { it.key.equals(key, ignoreCase = true) }
                ?.value
    }
}