// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity

import com.aifleet.identity.config.IdentityConfig
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication(
    scanBasePackages = [
        "com.aifleet.identity",
    ],
)
@EnableConfigurationProperties(IdentityConfig::class)
class IdentityApplication

fun main(args: Array<String>) {
    runApplication<IdentityApplication>(*args)
}