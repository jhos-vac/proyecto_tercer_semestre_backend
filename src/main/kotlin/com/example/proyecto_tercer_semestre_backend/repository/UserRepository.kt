package com.example.proyecto_tercer_semestre_backend.repository

import com.example.proyecto_tercer_semestre_backend.model.User
import com.example.proyecto_tercer_semestre_backend.model.UserStatus
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository

interface UserRepository : JpaRepository<User, Long> {

    @EntityGraph(attributePaths = ["skills"])
    override fun findAll(): List<User>

    fun existsByEmail(email: String): Boolean

    // Consulta derivada: usuarios con cierto estado que tengan al menos una de esas habilidades.
    @EntityGraph(attributePaths = ["skills"])
    fun findDistinctBySkillsIdInAndStatus(skillIds: Collection<Long>, status: UserStatus): List<User>
}
