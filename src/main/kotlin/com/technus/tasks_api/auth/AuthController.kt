package com.technus.tasks_api.auth

import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val repo: AuthRepository,
    private val jwt: JwtService
) {
    private val encoder = BCryptPasswordEncoder()

    @PostMapping("/sign_up")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody req: AuthReq): AuthRes {
        val email = req.email.lowercase().trim()

        if (repo.findUserByEmail(email) != null) {
            throw ConflictException("Email já cadastrado")
        }

        val password = requireNotNull(encoder.encode(req.password))
        val userId = repo.createUser(email, password)
        val (token, expiresAt) = jwt.generateToken(userId, email)
        repo.saveToken(userId, token, expiresAt)
        return AuthRes(token = token, expiresAt = expiresAt)
    }

    @PostMapping("/login")
    fun login(@Valid @RequestBody req: AuthReq): AuthRes {
        val user = repo.findUserByEmail(req.email)
            ?: throw UnauthorizedException("Credenciais inválidas")

        if (!encoder.matches(req.password, user.passwordHash)) {
            throw UnauthorizedException("Credenciais inválidas")
        }
        val (token, expiresAt) = jwt.generateToken(user.id, user.email)
        repo.saveToken(user.id, token, expiresAt)
        return AuthRes(token = token, expiresAt = expiresAt)
    }

    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logout(@RequestAttribute("authToken") token: String) {
        repo.revokeToken(token)
    }
}