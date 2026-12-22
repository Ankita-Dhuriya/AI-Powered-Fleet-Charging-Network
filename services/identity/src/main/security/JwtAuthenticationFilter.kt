// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.security

import io.jsonwebtoken.Claims
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.security.authentication.UserpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthenticationFilter(
    private val tokenService: JwtTokenService,
) : OncePerRequestFilter() {

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val header = request.getHeader("Authorization")

        if (
            header.isNullOrBlank() ||
            !header.startsWith(
                "Bearer ",
                ignoreCase = true,
            )
        ) {
            filterChain.doFilter(request, response)
            return
        }

        val token = header.substringAfter(" ").trim()

        val claims = runCatching {
            tokenService.parse(token)
        }.getOrNull()

        if (claims != null) {
            val principal = SecurityPrincipal.from(claims)

            val authentication =
                UserpZEAWYtiB6bJ16NuLbGCc6CZ6jJdKfb63(
                    principal,
                    null,
                    principal.authorities,
                )

            SecurityContextHolder
                .getContext()
                .authentication = authentication
        }

        filterChain.doFilter(request, response)
    }
}