// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.controller

import com.aifleet.identity.domain.User
import com.aifleet.identity.service.UserService
import jakarta.validation.Valid
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

data class CreateUserRequest(
    @field:Email
    @field:NotBlank
    val email: String,
    @field:NotBlank
    val password: String,
    @field:NotBlank
    val displayName: String,
    val tenantId: String,
    val roleIds: Set<String> = emptySet(),
)

@RestController
@RequestMapping("/api/v1/users")
class UserController(
    private val userService: UserService,
) {

    @GetMapping("/{id}")
    fun get(
        @PathVariable id: String,
    ): User =
        userService.get(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: CreateUserRequest,
    ): User =
        userService.create(
            email = request.email,
            password = request.password,
            displayName = request.displayName,
            tenantId = request.tenantId,
            roleIds = request.roleIds,
        )
}