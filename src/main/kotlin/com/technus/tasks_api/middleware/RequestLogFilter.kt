package com.technus.tasks_api.middleware

import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class RequestLogFilter : OncePerRequestFilter() {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun doFilterInternal(
        req: HttpServletRequest,
        res: HttpServletResponse,
        chain: FilterChain
    ) {
        val start = System.currentTimeMillis()
        chain.doFilter(req, res)
        val ms = System.currentTimeMillis() - start
        log.info("{} {} -> {} ({}ms)", req.method, req.requestURI, res.status, ms)
    }
}