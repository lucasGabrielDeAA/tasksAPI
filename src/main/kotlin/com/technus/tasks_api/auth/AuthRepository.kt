package com.technus.tasks_api.auth

import com.technus.tasks_api.db.AuthTokensTable
import com.technus.tasks_api.db.UsersTable
import org.jetbrains.exposed.sql.and
import org.jetbrains.exposed.sql.insert
import org.jetbrains.exposed.sql.insertAndGetId
import org.jetbrains.exposed.sql.selectAll
import org.jetbrains.exposed.sql.transactions.transaction
import org.jetbrains.exposed.sql.update
import org.springframework.stereotype.Repository

@Repository
class AuthRepository {

    fun findUserByEmail(email: String): UserRecord? = transaction {
        UsersTable.selectAll()
            .where { UsersTable.email eq email.lowercase().trim() }
            .singleOrNull()
            ?.let {
                UserRecord(
                    id = it[UsersTable.id].value,
                    email = it[UsersTable.email],
                    passwordHash = it[UsersTable.passwordHash]
                )
            }
    }

    fun createUser(email: String, passwordHash: String): Long = transaction {
        UsersTable.insertAndGetId {
            it[UsersTable.email] = email.lowercase().trim()
            it[UsersTable.passwordHash] = passwordHash
            it[UsersTable.createdAt] = System.currentTimeMillis()
        }.value
    }

    fun saveToken(userId: Long, token: String, expiresAt: Long) = transaction {
        AuthTokensTable.insert {
            it[AuthTokensTable.userId] = userId
            it[AuthTokensTable.token] = token
            it[AuthTokensTable.expiresAt] = expiresAt
            it[AuthTokensTable.revoked] = false
        }
    }

    fun isTokenActive(token: String): Boolean = transaction {
        val now = System.currentTimeMillis()
        AuthTokensTable.selectAll()
            .where {
                (AuthTokensTable.token eq token) and
                        (AuthTokensTable.revoked eq false) and
                        (AuthTokensTable.expiresAt greater now)
            }
            .count() > 0
    }

    fun revokeToken(token: String) = transaction {
        AuthTokensTable.update({ AuthTokensTable.token eq token }) {
            it[revoked] = true
        }
    }
}