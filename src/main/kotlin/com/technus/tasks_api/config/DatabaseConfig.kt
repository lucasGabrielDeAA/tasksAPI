package com.technus.tasks_api.config

import com.technus.tasks_api.db.AuthTokensTable
import com.technus.tasks_api.db.TasksTable
import com.technus.tasks_api.db.UsersTable
import jakarta.annotation.PostConstruct
import org.jetbrains.exposed.sql.Database
import org.jetbrains.exposed.sql.SchemaUtils
import org.jetbrains.exposed.sql.transactions.TransactionManager
import org.jetbrains.exposed.sql.transactions.transaction
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Configuration
import java.io.File
import java.sql.Connection

@Configuration
class DatabaseConfig(
    @Value("\${app.db.path}") private val dbPath: String
) {
    @PostConstruct
    fun init() {
        File(dbPath).parentFile?.mkdirs()

        Database.connect(
            url = "jdbc:sqlite:$dbPath?foreign_keys=true&journal_mode=WAL&busy_timeout=5000",
            driver = "org.sqlite.JDBC"
        )
        // Crítico: SQLite aceita apenas SERIALIZABLE ou READ_UNCOMMITTED
        TransactionManager.manager.defaultIsolationLevel = Connection.TRANSACTION_SERIALIZABLE

        transaction {
            SchemaUtils.create(UsersTable, AuthTokensTable, TasksTable)
        }
    }
}