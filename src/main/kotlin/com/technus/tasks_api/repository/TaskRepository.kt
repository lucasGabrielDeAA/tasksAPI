package com.technus.tasks_api.repository

import com.technus.tasks_api.db.TasksTable
import com.technus.tasks_api.model.Task
import org.jetbrains.exposed.sql.ResultRow
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.deleteWhere
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import org.springframework.stereotype.Repository

@Repository
class TaskRepository {

    private fun ResultRow.toTask() = Task(
        id = this[TasksTable.id].value,
        title = this[TasksTable.title],
        done = this[TasksTable.done]
    )

    fun findAll(userId: Long): List<Task> = transaction {
        TasksTable.selectAll()
            .where { TasksTable.userId eq userId }
            .orderBy(TasksTable.id)
            .map { it.toTask() }
    }

    fun findById(userId: Long, id: Long): Task? = transaction {
        TasksTable.selectAll()
            .where { (TasksTable.id eq id) and (TasksTable.userId eq userId) }
            .singleOrNull()
            ?.toTask()
    }

    fun save(userId: Long, title: String): Task = transaction {
        val clean = title.trim()
        val id = TasksTable.insertAndGetId {
            it[TasksTable.userId] = userId
            it[TasksTable.title] = clean
            it[TasksTable.done] = false
        }.value
        Task(id = id, title = clean, done = false)
    }

    fun toggle(userId: Long, id: Long): Task? = transaction {
        val current = findById(userId, id) ?: return@transaction null
        val nextDone = !current.done
        TasksTable.update({ (TasksTable.id eq id) and (TasksTable.userId eq userId) }) {
            it[done] = nextDone
        }
        current.copy(done = nextDone)
    }

    fun delete(userId: Long, id: Long): Boolean = transaction {
        TasksTable.deleteWhere {
            (TasksTable.id eq id) and (TasksTable.userId eq userId)
        } > 0
    }
}