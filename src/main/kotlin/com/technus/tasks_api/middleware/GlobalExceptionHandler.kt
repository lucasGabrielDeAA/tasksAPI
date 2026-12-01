package com.technus.tasks_api.middleware

import com.technus.tasks_api.auth.ConflictException
import com.technus.tasks_api.auth.UnauthorizedException
import org.springframework.http.HttpStatus
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(NoSuchElementException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun notFound(e: NoSuchElementException) =
        mapOf("error" to (e.message ?: "Recurso não encontrado"))

    @ExceptionHandler(MethodArgumentNotValidException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun badRequest(e: MethodArgumentNotValidException) = mapOf(
        "error" to "Payload inválido",
        "fields" to e.bindingResult.fieldErrors.associate {
            it.field to (it.defaultMessage ?: "inválido")
        }
    )

    @ExceptionHandler(UnauthorizedException::class)
    @ResponseStatus(HttpStatus.UNAUTHORIZED)
    fun unauthorized(e: UnauthorizedException) = mapOf("error" to (e.message ?: "Não autorizado"))

    @ExceptionHandler(ConflictException::class)
    @ResponseStatus(HttpStatus.CONFLICT)
    fun conflict(e: ConflictException) = mapOf("error" to (e.message ?: "Conflito"))

    @ExceptionHandler(HttpMessageNotReadableException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun invalidJson() = mapOf("error" to "JSON inválido ou campo obrigatório ausente")
}