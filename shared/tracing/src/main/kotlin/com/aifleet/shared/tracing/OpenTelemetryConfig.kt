// TODO: Generate the complete implementation for this source file.
package com.aifleet.shared.tracing

import io.opentelemetry.api.OpenTelemetry
import io.opentelemetry.api.common.Attributes
import io.opentelemetry.api.trace.Tracer
import io.opentelemetry.exporter.otlp.trace.OtlpGrpcSpanExporter
import io.opentelemetry.sdk.OpenTelemetrySdk
import io.opentelemetry.sdk.resources.Resource
import io.opentelemetry.sdk.trace.SdkTracerProvider
import io.opentelemetry.sdk.trace.export.BatchSpanProcessor
import io.opentelemetry.semconv.ServiceAttributes
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import java.time.Duration

/**
 * OpenTelemetry SDK configuration shared by JVM services.
 */
@Configuration
class OpenTelemetryConfig(
    private val properties: Properties
) {

    @Bean(destroyMethod = "close")
    fun openTelemetry(): OpenTelemetrySdk {
        val resource = Resource.getDefault().merge(
            Resource.create(
                Attributes.of(
                    ServiceAttributes.SERVICE_NAME,
                    properties.serviceName,
                    ServiceAttributes.SERVICE_VERSION,
                    properties.serviceVersion,
                    ServiceAttributes.SERVICE_NAMESPACE,
                    properties.serviceNamespace
                )
            )
        )

        val exporter = OtlpGrpcSpanExporter.builder()
            .setEndpoint(properties.otlpEndpoint)
            .setTimeout(
                Duration.ofMillis(properties.exportTimeoutMs)
            )
            .build()

        val processor = BatchSpanProcessor.builder(exporter)
            .setMaxQueueSize(properties.maxQueueSize)
            .setMaxExportBatchSize(properties.maxExportBatchSize)
            .setScheduleDelay(
                Duration.ofMillis(properties.scheduleDelayMs)
            )
            .build()

        val tracerProvider = SdkTracerProvider.builder()
            .setResource(resource)
            .addSpanProcessor(processor)
            .build()

        return OpenTelemetrySdk.builder()
            .setTracerProvider(tracerProvider)
            .build()
    }

    @Bean
    fun tracer(openTelemetry: OpenTelemetry): Tracer =
        openTelemetry.getTracer(
            properties.instrumentationScope,
            properties.serviceVersion
        )

    data class Properties(
        val serviceName: String,
        val serviceVersion: String = "1.0.0",
        val serviceNamespace: String = "ai-fleet-charging-network",
        val instrumentationScope: String = "com.aifleet",
        val otlpEndpoint: String = "http://otel-collector:4317",
        val exportTimeoutMs: Long = 10_000,
        val maxQueueSize: Int = 2_048,
        val maxExportBatchSize: Int = 512,
        val scheduleDelayMs: Long = 5_000
    ) {
        init {
            require(serviceName.isNotBlank())
            require(serviceVersion.isNotBlank())
            require(serviceNamespace.isNotBlank())
            require(instrumentationScope.isNotBlank())
            require(otlpEndpoint.startsWith("http://") || otlpEndpoint.startsWith("https://"))
            require(exportTimeoutMs > 0)
            require(maxQueueSize > 0)
            require(maxExportBatchSize in 1..maxQueueSize)
            require(scheduleDelayMs > 0)
        }
    }
}