package com.aifleet.state

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.kafka.annotation.EnableKafka

@SpringBootApplication
@EnableKafka
class VehicleStateApplication

fun main(args: Array<String>) {
    runApplication<VehicleStateApplication>(*args)
}