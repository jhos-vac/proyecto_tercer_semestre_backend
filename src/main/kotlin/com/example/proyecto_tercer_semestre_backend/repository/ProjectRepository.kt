package com.example.proyecto_tercer_semestre_backend.repository

import com.example.proyecto_tercer_semestre_backend.model.Project
import org.springframework.data.jpa.repository.EntityGraph
import org.springframework.data.jpa.repository.JpaRepository

interface ProjectRepository : JpaRepository<Project, Long> {

    // Trae los proyectos con sus habilidades en una sola consulta (evita el problema N+1).
    @EntityGraph(attributePaths = ["skills"])
    override fun findAll(): List<Project>
}
