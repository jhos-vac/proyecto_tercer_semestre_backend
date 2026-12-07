package com.example.proyecto_tercer_semestre_backend.exception

import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice

// Un solo lugar convierte cada error en su código HTTP correcto.
@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException::class)
    fun handleNotFound(ex: ResourceNotFoundException): ResponseEntity<ApiError> =
        buildResponse(HttpStatus.NOT_FOUND, ex.message ?: "Recurso no encontrado")

    @ExceptionHandler(ConflictException::class)
    fun handleConflict(ex: ConflictException): ResponseEntity<ApiError> =
        buildResponse(HttpStatus.CONFLICT, ex.message ?: "El recurso ya existe")

    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(ex: MethodArgumentNotValidException): ResponseEntity<ApiError> {
        val fields = ex.bindingResult.fieldErrors.associate { it.field to (it.defaultMessage ?: "Valor inválido") }
        return buildResponse(HttpStatus.BAD_REQUEST, "Datos inválidos", fields)
    }

    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleUnreadable(ex: HttpMessageNotReadableException): ResponseEntity<ApiError> =
        buildResponse(HttpStatus.BAD_REQUEST, "El cuerpo de la petición falta o tiene un formato inválido")

    // Respaldo por si una restricción de la base se viola sin pasar por las validaciones del service.
    @ExceptionHandler(DataIntegrityViolationException::class)
    fun handleDataIntegrity(ex: DataIntegrityViolationException): ResponseEntity<ApiError> =
        buildResponse(HttpStatus.CONFLICT, "Los datos violan una restricción de la base de datos")

    private fun buildResponse(
        status: HttpStatus,
        message: String,
        fields: Map<String, String> = emptyMap(),
    ): ResponseEntity<ApiError> = ResponseEntity.status(status).body(ApiError(status.value(), message, fields))
}
