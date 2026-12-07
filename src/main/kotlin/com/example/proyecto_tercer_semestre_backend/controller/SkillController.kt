package com.example.proyecto_tercer_semestre_backend.controller

import com.example.proyecto_tercer_semestre_backend.dto.SkillPatchRequest
import com.example.proyecto_tercer_semestre_backend.dto.SkillRequest
import com.example.proyecto_tercer_semestre_backend.dto.SkillResponse
import com.example.proyecto_tercer_semestre_backend.service.SkillService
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
@RequestMapping("/skills")
class SkillController(private val skillService: SkillService) {

    @GetMapping
    fun findAll(): List<SkillResponse> = skillService.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: Long): SkillResponse = skillService.findById(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: SkillRequest): SkillResponse = skillService.create(request)

    @PutMapping("/{id}")
    fun update(@PathVariable id: Long, @Valid @RequestBody request: SkillRequest): SkillResponse =
        skillService.update(id, request)

    @PatchMapping("/{id}")
    fun patch(@PathVariable id: Long, @Valid @RequestBody request: SkillPatchRequest): SkillResponse =
        skillService.patch(id, request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        skillService.delete(id)
    }
}
