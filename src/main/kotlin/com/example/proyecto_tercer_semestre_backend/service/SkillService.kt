package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.dto.SkillPatchRequest
import com.example.proyecto_tercer_semestre_backend.dto.SkillRequest
import com.example.proyecto_tercer_semestre_backend.dto.SkillResponse
import com.example.proyecto_tercer_semestre_backend.dto.toResponse
import com.example.proyecto_tercer_semestre_backend.exception.ConflictException
import com.example.proyecto_tercer_semestre_backend.exception.ResourceNotFoundException
import com.example.proyecto_tercer_semestre_backend.model.Skill
import com.example.proyecto_tercer_semestre_backend.repository.SkillRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class SkillService(private val skillRepository: SkillRepository) {

    @Transactional(readOnly = true)
    fun findAll(): List<SkillResponse> = skillRepository.findAll().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun findById(id: Long): SkillResponse = findSkill(id).toResponse()

    @Transactional
    fun create(request: SkillRequest): SkillResponse {
        ensureNameIsFree(request.name)
        return skillRepository.save(Skill(name = request.name)).toResponse()
    }

    @Transactional
    fun update(id: Long, request: SkillRequest): SkillResponse {
        val skill = findSkill(id)
        if (skill.name != request.name) ensureNameIsFree(request.name)
        skill.name = request.name
        return skill.toResponse()
    }

    @Transactional
    fun patch(id: Long, request: SkillPatchRequest): SkillResponse {
        val skill = findSkill(id)
        request.name?.let {
            if (skill.name != it) ensureNameIsFree(it)
            skill.name = it
        }
        return skill.toResponse()
    }

    @Transactional
    fun delete(id: Long) {
        if (!skillRepository.existsById(id)) throw notFound(id)
        skillRepository.deleteById(id)
    }

    // Lo usan los services de proyectos y usuarios para asignar habilidades.
    fun findSkillsByIds(ids: Set<Long>): Set<Skill> {
        val skills = skillRepository.findAllById(ids)
        val missingIds = ids - skills.mapNotNull { it.id }.toSet()
        if (missingIds.isNotEmpty()) throw ResourceNotFoundException("Habilidades no encontradas: $missingIds")
        return skills.toSet()
    }

    private fun findSkill(id: Long): Skill = skillRepository.findByIdOrNull(id) ?: throw notFound(id)

    private fun ensureNameIsFree(name: String) {
        if (skillRepository.existsByName(name)) throw ConflictException("Ya existe la habilidad '$name'")
    }

    private fun notFound(id: Long) = ResourceNotFoundException("Habilidad $id no encontrada")
}
