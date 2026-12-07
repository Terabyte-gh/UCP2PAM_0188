package com.example.ucp2pam_0188.data.model

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

data class LoginRequest(
    val email: String,
    val password: String
)

data class UserDto(
    val id: String,
    val username: String,
    val email: String? = null,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

data class RegisterResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val data: UserDto? = null
)

data class LoginResponse(
    val success: Boolean? = null,
    val message: String? = null,
    val token: String,
    val user: UserDto
)

data class UserSession(
    val token: String,
    val userId: String,
    val username: String,
    val email: String
)
