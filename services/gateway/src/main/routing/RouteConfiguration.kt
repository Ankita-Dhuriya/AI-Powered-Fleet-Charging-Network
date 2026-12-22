package com.aifleet.gateway.routing

import org.springframework.beans.factory.annotation.Value
import org.springframework.cloud.gateway.route.RouteLocator
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class RouteConfiguration(
    @Value("\${services.identity-url:http://localhost:8081}")
    private val identityUrl: String,
    @Value("\${services.fleet-url:http://localhost:8082}")
    private val fleetUrl: String,
    @Value("\${services.station-url:http://localhost:8083}")
    private val stationUrl: String,
    @Value("\${services.scheduler-url:http://localhost:8084}")
    private val schedulerUrl: String,
    @Value("\${services.optimizer-url:http://localhost:8085}")
    private val optimizerUrl: String,
) {

    @Bean
    fun routes(builder: RouteLocatorBuilder): RouteLocator {
        return builder.routes()
            .route("identity") {
                it.path("/api/v1/auth/**")
                    .uri(identityUrl)
            }
            .route("users") {
                it.path("/api/v1/users/**")
                    .uri(identityUrl)
            }
            .route("fleets") {
                it.path("/api/v1/fleets/**")
                    .uri(fleetUrl)
            }
            .route("vehicles") {
                it.path("/api/v1/vehicles/**")
                    .uri(fleetUrl)
            }
            .route("stations") {
                it.path("/api/v1/stations/**")
                    .uri(stationUrl)
            }
            .route("charging") {
                it.path("/api/v1/charging-sessions/**")
                    .uri(schedulerUrl)
            }
            .route("schedules") {
                it.path("/api/v1/schedules/**")
                    .uri(schedulerUrl)
            }
            .route("optimization") {
                it.path("/api/v1/optimization/**")
                    .uri(optimizerUrl)
            }
            .build()
    }
}