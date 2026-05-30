package com.businessassistant.data.repositories

import com.businessassistant.database.tables.UsersTable
import com.businessassistant.domain.models.User
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

interface UserRepository {
    suspend fun findByEmail(email: String): User?
    suspend fun findById(id: Int): User?
    suspend fun create(email: String, passwordHash: String, name: String): User
    suspend fun findPasswordHashByEmail(email: String): String?
}

class UserRepositoryImpl : UserRepository {

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    private fun rowToUser(row: ResultRow): User = User(
        id = row[UsersTable.id],
        email = row[UsersTable.email],
        name = row[UsersTable.name],
        createdAt = row[UsersTable.createdAt].format(formatter)
    )

    override suspend fun findByEmail(email: String): User? = newSuspendedTransaction {
        UsersTable.select { UsersTable.email eq email }
            .map { rowToUser(it) }
            .singleOrNull()
    }

    override suspend fun findById(id: Int): User? = newSuspendedTransaction {
        UsersTable.select { UsersTable.id eq id }
            .map { rowToUser(it) }
            .singleOrNull()
    }

    override suspend fun create(email: String, passwordHash: String, name: String): User = newSuspendedTransaction {
        val now = LocalDateTime.now()
        val id = UsersTable.insert {
            it[UsersTable.email] = email
            it[UsersTable.password] = passwordHash
            it[UsersTable.name] = name
            it[UsersTable.createdAt] = now
        } get UsersTable.id

        User(
            id = id,
            email = email,
            name = name,
            createdAt = now.format(formatter)
        )
    }

    override suspend fun findPasswordHashByEmail(email: String): String? = newSuspendedTransaction {
        UsersTable.select { UsersTable.email eq email }
            .map { it[UsersTable.password] }
            .singleOrNull()
    }
}
