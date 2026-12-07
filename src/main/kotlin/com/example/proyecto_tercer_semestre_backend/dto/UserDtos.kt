package com.example.proyecto_tercer_semestre_backend.dto

import com.example.proyecto_tercer_semestre_backend.model.User
import com.example.proyecto_tercer_semestre_backend.model.UserStatus
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size

data class UserRequest(
    @field:NotBlank(message = "El nombre es obligatorio")
    @field:Size(max = 100, message = "Máximo 100 caracteres")
    val fullName: String,

    @field:NotBlank(message = "El email es obligatorio")
    @field:Email(message = "El email no es válido")
    @field:Size(max = 100, message = "Máximo 100 caracteres")
    val email: String,

    @field:Size(max = 15, message = "Máximo 15 caracteres")
    val phone: String? = null,

    val status: UserStatus = UserStatus.ACTIVE,

    val skillIds: Set<Long> = emptySet(),
)

// PATCH: cada campo es opcional; solo se cambia lo que llega.
data class UserPatchRequest(
    @field:Pattern(regexp = ".*\\S.*", message = "El nombre no puede estar vacío")
    @field:Size(max = 100, message = "Máximo 100 caracteres")
    val fullName: String? = null,

    @field:Email(message = "El email no es válido")
    @field:Size(max = 100, message = "Máximo 100 caracteres")
    val email: String? = null,

    @field:Size(max = 15, message = "Máximo 15 caracteres")
    val phone: String? = null,

    val status: UserStatus? = null,

    val skillIds: Set<Long>? = null,
)

data class UserResponse(
    val id: Long,
    val fullName: String,
    val email: String,
    val phone: String?,
    val status: UserStatus,
    val skills: List<SkillResponse>,
)

fun User.toResponse() = UserResponse(
    id = id!!,
    fullName = fullName,
    email = email,
    phone = phone,
    status = status,
    skills = skills.map { it.toResponse() }.sortedBy { it.name },
)
