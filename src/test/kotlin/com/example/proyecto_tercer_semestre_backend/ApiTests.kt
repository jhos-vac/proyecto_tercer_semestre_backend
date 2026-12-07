package com.example.proyecto_tercer_semestre_backend

import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.http.MediaType
import org.springframework.test.context.ActiveProfiles
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.ResultActionsDsl
import org.springframework.test.web.servlet.delete
import org.springframework.test.web.servlet.get
import org.springframework.test.web.servlet.patch
import org.springframework.test.web.servlet.post
import org.springframework.transaction.annotation.Transactional

// Cada test corre en una transacción que se revierte al final: no se afectan entre sí.
@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
class ApiTests @Autowired constructor(
    private val mockMvc: MockMvc,
    private val objectMapper: ObjectMapper,
) {

    @Test
    fun `crear un proyecto con habilidades devuelve 201 y las habilidades`() {
        val kotlinId = createSkill("Kotlin")

        postJson("/projects", """{"title":"API de pagos","budget":1500.50,"skillIds":[$kotlinId]}""")
            .andExpect {
                status { isCreated() }
                jsonPath("$.budget") { value(1500.50) }
                jsonPath("$.skills[0].name") { value("Kotlin") }
            }
    }

    @Test
    fun `un POST con id no sobrescribe un proyecto existente`() {
        val existingId = createProject("Original")

        val newId = readId(postJson("/projects", """{"id":$existingId,"title":"Intruso"}"""))

        assertNotEquals(existingId, newId)
        mockMvc.get("/projects/$existingId").andExpect { jsonPath("$.title") { value("Original") } }
    }

    @Test
    fun `un proyecto inexistente devuelve 404`() {
        mockMvc.get("/projects/999999").andExpect {
            status { isNotFound() }
            jsonPath("$.status") { value(404) }
        }
    }

    @Test
    fun `datos inválidos devuelven 400 con el detalle por campo`() {
        postJson("/projects", """{"title":"","budget":-5}""").andExpect {
            status { isBadRequest() }
            jsonPath("$.fields.title") { exists() }
            jsonPath("$.fields.budget") { exists() }
        }
    }

    @Test
    fun `un email repetido devuelve 409`() {
        createUser("Ana", "ana@mail.com")

        postJson("/users", """{"fullName":"Otra Ana","email":"ana@mail.com"}""")
            .andExpect { status { isConflict() } }
    }

    @Test
    fun `PATCH de usuario solo cambia los campos enviados`() {
        val userId = createUser("Luis", "luis@mail.com", phone = "0991234567")

        mockMvc.patch("/users/$userId") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"status":"INACTIVE"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.status") { value("INACTIVE") }
            jsonPath("$.fullName") { value("Luis") }
            jsonPath("$.phone") { value("0991234567") }
        }
    }

    @Test
    fun `PATCH de proyecto solo cambia los campos enviados`() {
        val projectId = readId(postJson("/projects", """{"title":"Tienda","budget":800.00}"""))

        mockMvc.patch("/projects/$projectId") {
            contentType = MediaType.APPLICATION_JSON
            content = """{"title":"Tienda online"}"""
        }.andExpect {
            status { isOk() }
            jsonPath("$.title") { value("Tienda online") }
            jsonPath("$.budget") { value(800.00) }
        }
    }

    @Test
    fun `los candidatos son los usuarios activos con alguna habilidad del proyecto`() {
        val kotlinId = createSkill("Kotlin")
        val sqlId = createSkill("SQL")
        val projectId = createProject("Backend", skillIds = listOf(kotlinId))
        createUser("Activa con Kotlin", "a@mail.com", skillIds = listOf(kotlinId))
        createUser("Solo SQL", "b@mail.com", skillIds = listOf(sqlId))
        createUser("Inactiva con Kotlin", "c@mail.com", skillIds = listOf(kotlinId), status = "INACTIVE")

        mockMvc.get("/projects/$projectId/candidates").andExpect {
            status { isOk() }
            jsonPath("$.length()") { value(1) }
            jsonPath("$[0].fullName") { value("Activa con Kotlin") }
        }
    }

    @Test
    fun `eliminar devuelve 204 y luego el recurso ya no existe`() {
        val skillId = createSkill("Docker")

        mockMvc.delete("/skills/$skillId").andExpect { status { isNoContent() } }
        mockMvc.get("/skills/$skillId").andExpect { status { isNotFound() } }
    }

    private fun postJson(url: String, json: String): ResultActionsDsl = mockMvc.post(url) {
        contentType = MediaType.APPLICATION_JSON
        content = json
    }

    private fun readId(result: ResultActionsDsl): Long {
        val body = result.andExpect { status { isCreated() } }.andReturn().response.contentAsString
        return objectMapper.readTree(body)["id"].asLong()
    }

    private fun createSkill(name: String): Long = readId(postJson("/skills", """{"name":"$name"}"""))

    private fun createProject(title: String, skillIds: List<Long> = emptyList()): Long =
        readId(postJson("/projects", """{"title":"$title","skillIds":$skillIds}"""))

    private fun createUser(
        fullName: String,
        email: String,
        phone: String? = null,
        skillIds: List<Long> = emptyList(),
        status: String = "ACTIVE",
    ): Long {
        val phoneJson = phone?.let { "\"$it\"" } ?: "null"
        val json = """{"fullName":"$fullName","email":"$email","phone":$phoneJson,"status":"$status","skillIds":$skillIds}"""
        return readId(postJson("/users", json))
    }
}
