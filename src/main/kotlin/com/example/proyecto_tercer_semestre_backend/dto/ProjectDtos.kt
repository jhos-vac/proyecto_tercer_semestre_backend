package com.example.proyecto_tercer_semestre_backend.dto

import com.example.proyecto_tercer_semestre_backend.model.Project
import jakarta.validation.constraints.Digits
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.PositiveOrZero
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.time.LocalDate

data class ProjectRequest(
    @field:NotBlank(message = "El título es obligatorio")
    @field:Size(max = 150, message = "Máximo 150 caracteres")
    val title: String,

    @field:PositiveOrZero(message = "El presupuesto no puede ser negativo")
    @field:Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
    val budget: BigDecimal? = null,

    @field:Size(max = 1000, message = "Máximo 1000 caracteres")
    val description: String? = null,

    val deadline: LocalDate? = null,

    @field:Size(max = 50, message = "Máximo 50 caracteres")
    val workLevel: String? = null,

    @field:Size(max = 50, message = "Máximo 50 caracteres")
    val workType: String? = null,

    val skillIds: Set<Long> = emptySet(),
)

// PATCH: cada campo es opcional; solo se cambia lo que llega.
data class ProjectPatchRequest(
    @field:Pattern(regexp = ".*\\S.*", message = "El título no puede estar vacío")
    @field:Size(max = 150, message = "Máximo 150 caracteres")
    val title: String? = null,

    @field:PositiveOrZero(message = "El presupuesto no puede ser negativo")
    @field:Digits(integer = 8, fraction = 2, message = "Máximo 8 enteros y 2 decimales")
    val budget: BigDecimal? = null,

    @field:Size(max = 1000, message = "Máximo 1000 caracteres")
    val description: String? = null,

    val deadline: LocalDate? = null,

    @field:Size(max = 50, message = "Máximo 50 caracteres")
    val workLevel: String? = null,

    @field:Size(max = 50, message = "Máximo 50 caracteres")
    val workType: String? = null,

    val skillIds: Set<Long>? = null,
)

data class ProjectResponse(
    val id: Long,
    val title: String,
    val budget: BigDecimal?,
    val description: String?,
    val deadline: LocalDate?,
    val workLevel: String?,
    val workType: String?,
    val skills: List<SkillResponse>,
)

fun Project.toResponse() = ProjectResponse(
    id = id!!,
    title = title,
    budget = budget,
    description = description,
    deadline = deadline,
    workLevel = workLevel,
    workType = workType,
    skills = skills.map { it.toResponse() }.sortedBy { it.name },
)
