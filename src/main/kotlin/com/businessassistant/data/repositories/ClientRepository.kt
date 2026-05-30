package com.businessassistant.data.repositories

import com.businessassistant.database.tables.ClientsTable
import com.businessassistant.domain.models.Client
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

interface ClientRepository {
    suspend fun findAllByUser(userId: Int): List<Client>
    suspend fun findById(id: Int): Client?
    suspend fun create(userId: Int, name: String, email: String? = null, phone: String? = null, company: String? = null, notes: String? = null): Client
    suspend fun update(id: Int, name: String? = null, email: String? = null, phone: String? = null, company: String? = null, notes: String? = null): Client?
    suspend fun delete(id: Int): Boolean
}

class ClientRepositoryImpl : ClientRepository {

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    private fun rowToClient(row: ResultRow): Client = Client(
        id = row[ClientsTable.id],
        userId = row[ClientsTable.userId],
        name = row[ClientsTable.name],
        email = row[ClientsTable.email],
        phone = row[ClientsTable.phone],
        company = row[ClientsTable.company],
        notes = row[ClientsTable.notes],
        createdAt = row[ClientsTable.createdAt].format(formatter),
        updatedAt = row[ClientsTable.updatedAt].format(formatter)
    )

    override suspend fun findAllByUser(userId: Int): List<Client> = newSuspendedTransaction {
        ClientsTable.select { ClientsTable.userId eq userId }
            .orderBy(ClientsTable.createdAt to SortOrder.DESC)
            .map { rowToClient(it) }
    }

    override suspend fun findById(id: Int): Client? = newSuspendedTransaction {
        ClientsTable.select { ClientsTable.id eq id }
            .map { rowToClient(it) }
            .singleOrNull()
    }

    override suspend fun create(
        userId: Int,
        name: String,
        email: String?,
        phone: String?,
        company: String?,
        notes: String?
    ): Client = newSuspendedTransaction {
        val now = LocalDateTime.now()
        val id = ClientsTable.insert {
            it[ClientsTable.userId] = userId
            it[ClientsTable.name] = name
            it[ClientsTable.email] = email
            it[ClientsTable.phone] = phone
            it[ClientsTable.company] = company
            it[ClientsTable.notes] = notes
            it[ClientsTable.createdAt] = now
            it[ClientsTable.updatedAt] = now
        } get ClientsTable.id

        Client(
            id = id,
            userId = userId,
            name = name,
            email = email,
            phone = phone,
            company = company,
            notes = notes,
            createdAt = now.format(formatter),
            updatedAt = now.format(formatter)
        )
    }

    override suspend fun update(
        id: Int,
        name: String?,
        email: String?,
        phone: String?,
        company: String?,
        notes: String?
    ): Client? = newSuspendedTransaction {
        val existing = ClientsTable.select { ClientsTable.id eq id }
            .singleOrNull() ?: return@newSuspendedTransaction null

        val now = LocalDateTime.now()
        ClientsTable.update({ ClientsTable.id eq id }) {
            if (name != null) it[ClientsTable.name] = name
            if (email != null) it[ClientsTable.email] = email
            if (phone != null) it[ClientsTable.phone] = phone
            if (company != null) it[ClientsTable.company] = company
            if (notes != null) it[ClientsTable.notes] = notes
            it[ClientsTable.updatedAt] = now
        }

        ClientsTable.select { ClientsTable.id eq id }
            .map { rowToClient(it) }
            .singleOrNull()
    }

    override suspend fun delete(id: Int): Boolean = newSuspendedTransaction {
        val targetId = id
        ClientsTable.deleteWhere { ClientsTable.id eq targetId } > 0
    }
}
