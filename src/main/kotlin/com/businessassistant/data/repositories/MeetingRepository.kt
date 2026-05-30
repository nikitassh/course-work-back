package com.businessassistant.data.repositories

import com.businessassistant.database.tables.ClientsTable
import com.businessassistant.database.tables.MeetingsTable
import com.businessassistant.domain.models.Meeting
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

interface MeetingRepository {
    suspend fun findAllByUser(userId: Int, date: String? = null, from: String? = null, to: String? = null): List<Meeting>
    suspend fun findById(id: Int): Meeting?
    suspend fun create(userId: Int, clientId: Int? = null, title: String, description: String? = null, startTime: String, endTime: String? = null): Meeting
    suspend fun update(id: Int, title: String? = null, description: String? = null, clientId: Int? = null, startTime: String? = null, endTime: String? = null): Meeting?
    suspend fun delete(id: Int): Boolean
}

class MeetingRepositoryImpl : MeetingRepository {

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    private fun rowToMeeting(row: ResultRow, clientName: String?): Meeting = Meeting(
        id = row[MeetingsTable.id],
        userId = row[MeetingsTable.userId],
        clientId = row[MeetingsTable.clientId],
        clientName = clientName,
        title = row[MeetingsTable.title],
        description = row[MeetingsTable.description],
        startTime = row[MeetingsTable.startTime].format(formatter),
        endTime = row[MeetingsTable.endTime]?.format(formatter),
        createdAt = row[MeetingsTable.createdAt].format(formatter)
    )

    override suspend fun findAllByUser(userId: Int, date: String?, from: String?, to: String?): List<Meeting> =
        newSuspendedTransaction {
            val join = MeetingsTable.leftJoin(ClientsTable, { MeetingsTable.clientId }, { ClientsTable.id })
            var query = join.select { MeetingsTable.userId eq userId }

            if (date != null) {
                val dateDt = LocalDateTime.parse("${date}T00:00:00", formatter)
                val nextDay = dateDt.plusDays(1)
                query = query
                    .andWhere { MeetingsTable.startTime greaterEq dateDt }
                    .andWhere { MeetingsTable.startTime less nextDay }
            }
            if (from != null) {
                val fromDt = LocalDateTime.parse(from, formatter)
                query = query.andWhere { MeetingsTable.startTime greaterEq fromDt }
            }
            if (to != null) {
                val toDt = LocalDateTime.parse(to, formatter)
                query = query.andWhere { MeetingsTable.startTime lessEq toDt }
            }

            query.orderBy(MeetingsTable.startTime to SortOrder.ASC).map { row ->
                val clientName = row.getOrNull(ClientsTable.name)
                rowToMeeting(row, clientName)
            }
        }

    override suspend fun findById(id: Int): Meeting? = newSuspendedTransaction {
        val join = MeetingsTable.leftJoin(ClientsTable, { MeetingsTable.clientId }, { ClientsTable.id })
        join.select { MeetingsTable.id eq id }
            .map { row ->
                val clientName = row.getOrNull(ClientsTable.name)
                rowToMeeting(row, clientName)
            }
            .singleOrNull()
    }

    override suspend fun create(
        userId: Int,
        clientId: Int?,
        title: String,
        description: String?,
        startTime: String,
        endTime: String?
    ): Meeting = newSuspendedTransaction {
        val now = LocalDateTime.now()
        val startTimeDt = LocalDateTime.parse(startTime, formatter)
        val endTimeDt = endTime?.let { LocalDateTime.parse(it, formatter) }

        val id = MeetingsTable.insert {
            it[MeetingsTable.userId] = userId
            it[MeetingsTable.clientId] = clientId
            it[MeetingsTable.title] = title
            it[MeetingsTable.description] = description
            it[MeetingsTable.startTime] = startTimeDt
            it[MeetingsTable.endTime] = endTimeDt
            it[MeetingsTable.createdAt] = now
        } get MeetingsTable.id

        val clientName = if (clientId != null) {
            ClientsTable.select { ClientsTable.id eq clientId }
                .map { it[ClientsTable.name] }
                .singleOrNull()
        } else null

        Meeting(
            id = id,
            userId = userId,
            clientId = clientId,
            clientName = clientName,
            title = title,
            description = description,
            startTime = startTime,
            endTime = endTime,
            createdAt = now.format(formatter)
        )
    }

    override suspend fun update(
        id: Int,
        title: String?,
        description: String?,
        clientId: Int?,
        startTime: String?,
        endTime: String?
    ): Meeting? = newSuspendedTransaction {
        MeetingsTable.select { MeetingsTable.id eq id }
            .singleOrNull() ?: return@newSuspendedTransaction null

        val startTimeDt = startTime?.let { LocalDateTime.parse(it, formatter) }
        val endTimeDt = endTime?.let { LocalDateTime.parse(it, formatter) }

        MeetingsTable.update({ MeetingsTable.id eq id }) {
            if (title != null) it[MeetingsTable.title] = title
            if (description != null) it[MeetingsTable.description] = description
            if (clientId != null) it[MeetingsTable.clientId] = clientId
            if (startTimeDt != null) it[MeetingsTable.startTime] = startTimeDt
            if (endTimeDt != null) it[MeetingsTable.endTime] = endTimeDt
        }

        findById(id)
    }

    override suspend fun delete(id: Int): Boolean = newSuspendedTransaction {
        val targetId = id
        MeetingsTable.deleteWhere { MeetingsTable.id eq targetId } > 0
    }
}
