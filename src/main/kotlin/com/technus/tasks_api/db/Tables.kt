package com.technus.tasks_api.db

import org.jetbrains.exposed.dao.id.LongIdTable
import org.jetbrains.exposed.sql.ReferenceOption

object UsersTable : LongIdTable("users") {
    val email = varchar("email", 255).uniqueIndex()
    val passwordHash = varchar("password_hash", 100)
    val createdAt = long("created_at")
}

object AuthTokensTable : LongIdTable("auth_tokens") {
    val userId = reference("user_id", UsersTable, onDelete = ReferenceOption.CASCADE)
    val token = text("token").uniqueIndex()
    val expiresAt = long("expires_at")
    val revoked = bool("revoked").default(false)
}

object TasksTable : LongIdTable("tasks") {
    val userId = reference("user_id", UsersTable, onDelete = ReferenceOption.CASCADE)
    val title = varchar("title", 255)
    val done = bool("done").default(false)
}