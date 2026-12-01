package com.technus.tasks_api.model

import jakarta.validation.constraints.NotBlank

data class Task(
    val id: Long,
    val title: String,
    val done: Boolean = false
)

data class CreateTaskReq(
    @field:NotBlank(message = "o título da task é obrigatório")
    val title: String
)