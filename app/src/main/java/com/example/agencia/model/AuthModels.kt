package com.example.agencia.model

data class RegistroRequest(
    val nombre: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UsuarioResponse(
    val id: Long,
    val nombre: String,
    val email: String,
    val rol: String, // Recibirá "USER" o "ADMIN" desde Spring Boot
    val mensaje: String? = null
)