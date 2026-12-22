package com.aifleet.telemetry

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.kafka.annotation.EnableKafka

@SpringBootApplication
@EnableKafka
class TelemetryApplication

fun main(args: Array<String>) {
    runApplication<TelemetryApplication>(*args)
}