package com.technus.tasks_api.controller

import com.technus.tasks_api.model.CreateTaskReq
import com.technus.tasks_api.model.Task
import com.technus.tasks_api.repository.TaskRepository
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/tasks")
class TaskController(private val repo: TaskRepository) {

    @GetMapping
    fun list(@RequestAttribute("authUserId") userId: Long): List<Task> =
        repo.findAll(userId)

    @GetMapping("/{id}")
    fun get(
        @RequestAttribute("authUserId") userId: Long,
        @PathVariable id: Long
    ): Task = repo.findById(userId, id) ?: throw NoSuchElementException("Task $id não encontrada")

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @RequestAttribute("authUserId") userId: Long,
        @Valid @RequestBody req: CreateTaskReq
    ): Task = repo.save(userId, req.title)

    @PatchMapping("/{id}/toggle")
    fun toggle(
        @RequestAttribute("authUserId") userId: Long,
        @PathVariable id: Long
    ): Task = repo.toggle(userId, id) ?: throw NoSuchElementException("Task $id não encontrada")

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @RequestAttribute("authUserId") userId: Long,
        @PathVariable id: Long
    ) {
        if (!repo.delete(userId, id)) throw NoSuchElementException("Task $id não encontrada")
    }
}