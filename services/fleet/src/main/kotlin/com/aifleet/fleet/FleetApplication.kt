package com.aifleet.fleet

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(
    scanBasePackages = ["com.aifleet.fleet"],
)
class FleetApplication

fun main(args: Array<String>) {
    runApplication<FleetApplication>(*args)
}