package com.technus.tasks_api.auth

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

@Service
class JwtService(
    @Value("\${app.jwt.secret}") secret: String,
    @Value("\${app.jwt.expiration-ms}") private val expirationMs: Long
) {
    private val key: SecretKey = Keys.hmacShaKeyFor(secret.toByteArray(Charsets.UTF_8))

    fun generateToken(userId: Long, email: String): Pair<String, Long> {
        val now = System.currentTimeMillis()
        val exp = now + expirationMs
        val token = Jwts.builder()
            .id(UUID.randomUUID().toString()) // Garante token único mesmo em logins no mesmo segundo
            .subject(email)
            .claim("uid", userId)
            .issuedAt(Date(now))
            .expiration(Date(exp))
            .signWith(key)
            .compact()
        return token to exp
    }

    fun parseToken(token: String): JwtClaims {
        val claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
        return JwtClaims(
            userId = (claims["uid"] as Number).toLong(),
            email = claims.subject
        )
    }
}