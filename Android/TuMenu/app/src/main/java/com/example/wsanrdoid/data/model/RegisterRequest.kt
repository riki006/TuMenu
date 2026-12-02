package com.example.wsanrdoid.data.model

data class RegisterRequest(
    val nombre: String,
    val correo: String,
    val password: String
)

data class RegisterResponse(
    val status: String,
    val message: String
)
