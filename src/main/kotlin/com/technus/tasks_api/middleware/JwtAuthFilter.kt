package com.technus.tasks_api.middleware

import com.technus.tasks_api.auth.AuthRepository
import com.technus.tasks_api.auth.JwtService
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthFilter(
    private val jwt: JwtService,
    private val authRepo: AuthRepository
) : OncePerRequestFilter() {

    private val publicPaths = setOf("/api/auth/sign_up", "/api/auth/login")

    override fun shouldNotFilter(request: HttpServletRequest): Boolean =
        request.requestURI in publicPaths || request.method == "OPTIONS"

    override fun doFilterInternal(
        req: HttpServletRequest,
        res: HttpServletResponse,
        chain: FilterChain
    ) {
        val token = req.getHeader("Authorization")
            ?.takeIf { it.startsWith("Bearer ") }
            ?.removePrefix("Bearer ")
            ?.trim()

        val claims = token
            ?.takeIf { authRepo.isTokenActive(it) }
            ?.let { runCatching { jwt.parseToken(it) }.getOrNull() }

        if (claims == null) {
            res.status = HttpServletResponse.SC_UNAUTHORIZED
            res.contentType = "application/json"
            res.writer.write("""{"error":"Token ausente, inválido ou revogado"}""")
            return
        }

        req.setAttribute("authUserId", claims.userId)
        req.setAttribute("authEmail", claims.email)
        req.setAttribute("authToken", token)
        chain.doFilter(req, res)
    }
}