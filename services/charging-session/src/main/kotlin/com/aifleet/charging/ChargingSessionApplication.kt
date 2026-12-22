package com.aifleet.charging

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

@SpringBootApplication(
    scanBasePackages = ["com.aifleet.charging"],
)
class ChargingSessionApplication

fun main(args: Array<String>) {
    runApplication<ChargingSessionApplication>(*args)
}