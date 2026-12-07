package com.example.proyecto_tercer_semestre_backend.exception

data class ApiError(
    val status: Int,
    val message: String,
    val fields: Map<String, String> = emptyMap(),
)
