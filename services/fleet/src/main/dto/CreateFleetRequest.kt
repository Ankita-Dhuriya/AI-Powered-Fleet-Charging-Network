// TODO: Generate the complete implementation for this source file.

package com.aifleet.fleet.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class CreateFleetRequest(
    @field:NotBlank
    @field:Size(max = 150)
    val name: String,

    @field:Size(max = 500)
    val description: String? = null,
)