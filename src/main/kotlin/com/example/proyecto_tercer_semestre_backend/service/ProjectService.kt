package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.dto.ProjectPatchRequest
import com.example.proyecto_tercer_semestre_backend.dto.ProjectRequest
import com.example.proyecto_tercer_semestre_backend.dto.ProjectResponse
import com.example.proyecto_tercer_semestre_backend.dto.UserResponse
import com.example.proyecto_tercer_semestre_backend.dto.toResponse
import com.example.proyecto_tercer_semestre_backend.exception.ResourceNotFoundException
import com.example.proyecto_tercer_semestre_backend.model.Project
import com.example.proyecto_tercer_semestre_backend.repository.ProjectRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class ProjectService(
    private val projectRepository: ProjectRepository,
    private val skillService: SkillService,
    private val userService: UserService,
) {

    @Transactional(readOnly = true)
    fun findAll(): List<ProjectResponse> = projectRepository.findAll().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun findById(id: Long): ProjectResponse = findProject(id).toResponse()

    @Transactional
    fun create(request: ProjectRequest): ProjectResponse {
        val project = Project(title = request.title)
        copyRequestInto(project, request)
        return projectRepository.save(project).toResponse()
    }

    @Transactional
    fun update(id: Long, request: ProjectRequest): ProjectResponse {
        val project = findProject(id)
        copyRequestInto(project, request)
        return project.toResponse()
    }

    @Transactional
    fun patch(id: Long, request: ProjectPatchRequest): ProjectResponse {
        val project = findProject(id)
        request.title?.let { project.title = it }
        request.budget?.let { project.budget = it }
        request.description?.let { project.description = it }
        request.deadline?.let { project.deadline = it }
        request.workLevel?.let { project.workLevel = it }
        request.workType?.let { project.workType = it }
        request.skillIds?.let { replaceSkills(project, it) }
        return project.toResponse()
    }

    @Transactional
    fun delete(id: Long) {
        if (!projectRepository.existsById(id)) throw notFound(id)
        projectRepository.deleteById(id)
    }

    // Usuarios activos que tienen al menos una de las habilidades que pide el proyecto.
    @Transactional(readOnly = true)
    fun findCandidates(id: Long): List<UserResponse> {
        val skillIds = findProject(id).skills.mapNotNull { it.id }
        return userService.findActiveWithAnySkill(skillIds)
    }

    private fun copyRequestInto(project: Project, request: ProjectRequest) {
        project.title = request.title
        project.budget = request.budget
        project.description = request.description
        project.deadline = request.deadline
        project.workLevel = request.workLevel
        project.workType = request.workType
        replaceSkills(project, request.skillIds)
    }

    private fun replaceSkills(project: Project, skillIds: Set<Long>) {
        project.skills.clear()
        project.skills.addAll(skillService.findSkillsByIds(skillIds))
    }

    private fun findProject(id: Long): Project = projectRepository.findByIdOrNull(id) ?: throw notFound(id)

    private fun notFound(id: Long) = ResourceNotFoundException("Proyecto $id no encontrado")
}
