package com.example.proyecto_tercer_semestre_backend.controller

import com.example.proyecto_tercer_semestre_backend.dto.ProjectPatchRequest
import com.example.proyecto_tercer_semestre_backend.dto.ProjectRequest
import com.example.proyecto_tercer_semestre_backend.dto.ProjectResponse
import com.example.proyecto_tercer_semestre_backend.dto.UserResponse
import com.example.proyecto_tercer_semestre_backend.service.ProjectService
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/projects")
class ProjectController(private val projectService: ProjectService) {

    @GetMapping
    fun findAll(): List<ProjectResponse> = projectService.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): ProjectResponse = projectService.findById(id)

    @GetMapping("/{id}/candidates")
    fun findCandidates(@PathVariable id: Long): List<UserResponse> = projectService.findCandidates(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: ProjectRequest): ProjectResponse = projectService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: ProjectRequest): ProjectResponse =
        projectService.update(id, request)

    @PatchMapping("/{id}")
    fun patch(@PathVariable id: Long, @Valid @RequestBody request: ProjectPatchRequest): ProjectResponse =
        projectService.patch(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        projectService.delete(id)
    }
}
