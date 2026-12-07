package com.example.proyecto_tercer_semestre_backend.service

import com.example.proyecto_tercer_semestre_backend.dto.UserPatchRequest
import com.example.proyecto_tercer_semestre_backend.dto.UserRequest
import com.example.proyecto_tercer_semestre_backend.dto.UserResponse
import com.example.proyecto_tercer_semestre_backend.dto.toResponse
import com.example.proyecto_tercer_semestre_backend.exception.ConflictException
import com.example.proyecto_tercer_semestre_backend.exception.ResourceNotFoundException
import com.example.proyecto_tercer_semestre_backend.model.User
import com.example.proyecto_tercer_semestre_backend.model.UserStatus
import com.example.proyecto_tercer_semestre_backend.repository.UserRepository
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class UserService(
    private val userRepository: UserRepository,
    private val skillService: SkillService,
) {

    @Transactional(readOnly = true)
    fun findAll(): List<UserResponse> = userRepository.findAll().map { it.toResponse() }

    @Transactional(readOnly = true)
    fun findById(id: Long): UserResponse = findUser(id).toResponse()

    @Transactional
    fun create(request: UserRequest): UserResponse {
        ensureEmailIsFree(request.email)
        val user = User(
            fullName = request.fullName,
            email = request.email,
            phone = request.phone,
            status = request.status,
        )
        user.skills.addAll(skillService.findSkillsByIds(request.skillIds))
        return userRepository.save(user).toResponse()
    }

    @Transactional
    fun update(id: Long, request: UserRequest): UserResponse {
        val user = findUser(id)
        if (user.email != request.email) ensureEmailIsFree(request.email)
        user.fullName = request.fullName
        user.email = request.email
        user.phone = request.phone
        user.status = request.status
        replaceSkills(user, request.skillIds)
        return user.toResponse()
    }

    @Transactional
    fun patch(id: Long, request: UserPatchRequest): UserResponse {
        val user = findUser(id)
        request.fullName?.let { user.fullName = it }
        request.email?.let {
            if (user.email != it) ensureEmailIsFree(it)
            user.email = it
        }
        request.phone?.let { user.phone = it }
        request.status?.let { user.status = it }
        request.skillIds?.let { replaceSkills(user, it) }
        return user.toResponse()
    }

    @Transactional
    fun delete(id: Long) {
        if (!userRepository.existsById(id)) throw notFound(id)
        userRepository.deleteById(id)
    }

    // Usuarios activos que tienen al menos una de las habilidades pedidas.
    fun findActiveWithAnySkill(skillIds: Collection<Long>): List<UserResponse> {
        if (skillIds.isEmpty()) return emptyList()
        return userRepository.findDistinctBySkillsIdInAndStatus(skillIds, UserStatus.ACTIVE)
            .map { it.toResponse() }
    }

    private fun replaceSkills(user: User, skillIds: Set<Long>) {
        user.skills.clear()
        user.skills.addAll(skillService.findSkillsByIds(skillIds))
    }

    private fun findUser(id: Long): User = userRepository.findByIdOrNull(id) ?: throw notFound(id)

    private fun ensureEmailIsFree(email: String) {
        if (userRepository.existsByEmail(email)) throw ConflictException("Ya existe un usuario con el email $email")
    }

    private fun notFound(id: Long) = ResourceNotFoundException("Usuario $id no encontrado")
}
