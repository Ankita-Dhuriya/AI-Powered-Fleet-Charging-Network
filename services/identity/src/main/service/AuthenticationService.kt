// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.service

import com.aifleet.identity.config.IdentityConfig
import com.aifleet.identity.controller.TokenResponse
import com.aifleet.identity.domain.User
import com.aifleet.identity.repository.UserRepository
import com.aifleet.identity.security.JwtTokenService
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Clock
import java.time.Duration
import java.time.Instant

class AuthenticationException(
    message: String = "Invalid credentials",
) : RuntimeException(message)

@Service
class AuthenticationService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val tokenService: JwtTokenService,
    private val config: IdentityConfig,
    private val clock: Clock = Clock.systemUTC(),
) {

    @Transactional
    fun authenticate(
        email: String,
        password: String,
    ): TokenResponse {
        val user = userRepository.findByEmail(
            email.trim().lowercase(),
        ).orElseThrow {
            AuthenticationException()
        }

        validateAccount(user)

        if (!passwordEncoder.matches(password, user.passwordHash)) {
            recordFailure(user)
            throw AuthenticationException()
        }

        resetFailures(user)

        val now = Instant.now(clock)
        val expiry = now.plus(
            Duration.ofMinutes(config.accessTokenMinutes),
        )

        user.lastLoginAt = now
        userRepository.save(user)

        return TokenResponse(
            accessToken = tokenService.generate(
                user,
                expiry,
            ),
            expiresInSeconds =
                Duration.between(now, expiry).seconds,
        )
    }

    private fun validateAccount(user: User) {
        if (!user.enabled) {
            throw AuthenticationException()
        }

        val lockedUntil = user.lockedUntil

        if (
            lockedUntil != null &&
            lockedUntil.isAfter(Instant.now(clock))
        ) {
            throw AuthenticationException()
        }

        if (
            lockedUntil != null &&
            !lockedUntil.isAfter(Instant.now(clock))
        ) {
            user.lockedUntil = null
            user.failedLoginAttempts = 0
        }
    }

    private fun recordFailure(user: User) {
        user.failedLoginAttempts++

        if (
            user.failedLoginAttempts >=
            config.maxFailedLoginAttempts
        ) {
            user.lockedUntil = Instant.now(clock).plus(
                Duration.ofMinutes(config.lockoutMinutes),
            )
        }

        userRepository.save(user)
    }

    private fun resetFailures(user: User) {
        user.failedLoginAttempts = 0
        user.lockedUntil = null
    }
}