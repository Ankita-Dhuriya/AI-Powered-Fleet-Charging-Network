// TODO: Generate the complete implementation for this source file.

package com.aifleet.identity.controller

import com.aifleet.identity.domain.Role
import com.aifleet.identity.service.RoleService
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

data class CreateRoleRequest(
    @field:NotBlank
    val name: String,
    val permissions: Set<String> = emptySet(),
)

@RestController
@RequestMapping("/api/v1/roles")
class RoleController(
    private val roleService: RoleService,
) {

    @GetMapping
    fun list(): List<Role> =
        roleService.list()

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @Valid @RequestBody request: CreateRoleRequest,
    ): Role =
        roleService.create(
            request.name,
            request.permissions,
        )
}