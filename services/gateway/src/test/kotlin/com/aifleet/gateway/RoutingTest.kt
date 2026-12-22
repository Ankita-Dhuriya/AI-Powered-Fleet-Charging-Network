package com.aifleet.gateway

import com.aifleet.gateway.routing.RouteConfiguration
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Test
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder
import org.springframework.web.server.ServerWebExchange

class RoutingTest {

    @Test
    fun `route configuration can be instantiated`() {
        val builder = RouteLocatorBuilder(
            org.springframework.context.annotation.AnnotationConfigApplicationContext(),
        )

        val configuration = RouteConfiguration(
            identityUrl = "http://identity",
            fleetUrl = "http://fleet",
            stationUrl = "http://station",
            schedulerUrl = "http://scheduler",
            optimizerUrl = "http://optimizer",
        )

        assertNotNull(configuration.routes(builder))
    }
}