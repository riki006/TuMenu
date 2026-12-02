
package com.example.wsanrdoid.data.model

data class LoginResponse(
    val status: String,
    val message: String,
    val token: String? = null,
    val user: User? = null
)