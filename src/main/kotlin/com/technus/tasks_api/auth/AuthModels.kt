package com.technus.tasks_api.auth

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
data class AuthReq(
    @field:NotBlank(message = "email é obrigatório")
    @field:Email(message = "email inválido")
    val email: String,
    @field:NotBlank(message = "password é obrigatório")
    @field:Pattern(
        regexp = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[@\$!%*?&.#_-]).{8,72}\$",
        message = "senha deve ter 8-72 chars, maiúscula, minúscula, número e símbolo"
    )
    val password: String
)
data class AuthRes(
    val token: String,
    val type: String = "Bearer",
    val expiresAt: Long
)
data class UserRecord(val id: Long, val email: String, val passwordHash: String)
data class JwtClaims(val userId: Long, val email: String)
class UnauthorizedException(message: String) : RuntimeException(message)
class ConflictException(message: String) : RuntimeException(message)

