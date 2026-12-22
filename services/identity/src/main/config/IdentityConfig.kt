// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.config

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "identity")
data class IdentityConfig(
    val accessTokenMinutes: Long = 15,
    val refreshTokenDays: Long = 30,
    val maxFailedLoginAttempts: Int = 5,
    val lockoutMinutes: Long = 15,
) {
    init {
        require(accessTokenMinutes in 1..60)
        require(refreshTokenDays in 1..365)
        require(maxFailedLoginAttempts in 1..20)
        require(lockoutMinutes in 1..1440)
    }
}