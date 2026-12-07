package com.example.proyecto_tercer_semestre_backend.dto

import com.example.proyecto_tercer_semestre_backend.model.Skill
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class SkillRequest(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(max = 100, message = "Máximo 100 caracteres")
    val name: String,
)

// PATCH: el nombre es opcional; si no llega, no se cambia.
data class SkillPatchRequest(
    @field:Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar vacío")
    @field:Size(max = 100, message = "Máximo 100 caracteres")
    val name: String? = null,
)

data class SkillResponse(
    val id: Long,
    val name: String,
)

fun Skill.toResponse() = SkillResponse(id = id!!, name = name)
