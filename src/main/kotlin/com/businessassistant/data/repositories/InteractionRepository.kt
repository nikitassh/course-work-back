package com.businessassistant.data.repositories

import com.businessassistant.database.tables.InteractionsTable
import com.businessassistant.domain.models.Interaction
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

interface InteractionRepository {
    suspend fun findAllByClient(clientId: Int): List<Interaction>
    suspend fun create(clientId: Int, userId: Int, type: String, description: String, aiSummary: String? = null): Interaction
}

class InteractionRepositoryImpl : InteractionRepository {

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    private fun rowToInteraction(row: ResultRow): Interaction = Interaction(
        id = row[InteractionsTable.id],
        clientId = row[InteractionsTable.clientId],
        userId = row[InteractionsTable.userId],
        type = row[InteractionsTable.type],
        description = row[InteractionsTable.description],
        aiSummary = row[InteractionsTable.aiSummary],
        createdAt = row[InteractionsTable.createdAt].format(formatter)
    )

    override suspend fun findAllByClient(clientId: Int): List<Interaction> = newSuspendedTransaction {
        InteractionsTable.select { InteractionsTable.clientId eq clientId }
            .orderBy(InteractionsTable.createdAt to SortOrder.DESC)
            .map { rowToInteraction(it) }
    }

    override suspend fun create(
        clientId: Int,
        userId: Int,
        type: String,
        description: String,
        aiSummary: String?
    ): Interaction = newSuspendedTransaction {
        val now = LocalDateTime.now()
        val id = InteractionsTable.insert {
            it[InteractionsTable.clientId] = clientId
            it[InteractionsTable.userId] = userId
            it[InteractionsTable.type] = type
            it[InteractionsTable.description] = description
            it[InteractionsTable.aiSummary] = aiSummary
            it[InteractionsTable.createdAt] = now
        } get InteractionsTable.id

        Interaction(
            id = id,
            clientId = clientId,
            userId = userId,
            type = type,
            description = description,
            aiSummary = aiSummary,
            createdAt = now.format(formatter)
        )
    }
}
