package com.businessassistant.data.repositories

import com.businessassistant.database.tables.TasksTable
import com.businessassistant.domain.models.Task
import org.jetbrains.exposed.sql.*
import org.jetbrains.exposed.sql.SqlExpressionBuilder.eq
import org.jetbrains.exposed.sql.transactions.experimental.newSuspendedTransaction
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter

interface TaskRepository {
    suspend fun findAllByUser(userId: Int, status: String? = null, priority: String? = null, sort: String? = null): List<Task>
    suspend fun findById(id: Int): Task?
    suspend fun create(userId: Int, title: String, description: String? = null, priority: String = "MEDIUM", deadline: String? = null): Task
    suspend fun update(id: Int, title: String? = null, description: String? = null, priority: String? = null, status: String? = null, deadline: String? = null): Task?
    suspend fun delete(id: Int): Boolean
}

class TaskRepositoryImpl : TaskRepository {

    private val formatter = DateTimeFormatter.ISO_LOCAL_DATE_TIME

    private fun rowToTask(row: ResultRow): Task = Task(
        id = row[TasksTable.id],
        userId = row[TasksTable.userId],
        title = row[TasksTable.title],
        description = row[TasksTable.description],
        priority = row[TasksTable.priority],
        status = row[TasksTable.status],
        deadline = row[TasksTable.deadline]?.format(formatter),
        createdAt = row[TasksTable.createdAt].format(formatter),
        updatedAt = row[TasksTable.updatedAt].format(formatter)
    )

    override suspend fun findAllByUser(userId: Int, status: String?, priority: String?, sort: String?): List<Task> =
        newSuspendedTransaction {
            var query = TasksTable.select { TasksTable.userId eq userId }
            if (status != null) {
                query = query.andWhere { TasksTable.status eq status }
            }
            if (priority != null) {
                query = query.andWhere { TasksTable.priority eq priority }
            }
            val ordered = when (sort) {
                "deadline_asc" -> query.orderBy(TasksTable.deadline to SortOrder.ASC_NULLS_LAST)
                "deadline_desc" -> query.orderBy(TasksTable.deadline to SortOrder.DESC_NULLS_LAST)
                "created_asc" -> query.orderBy(TasksTable.createdAt to SortOrder.ASC)
                "created_desc" -> query.orderBy(TasksTable.createdAt to SortOrder.DESC)
                else -> query.orderBy(TasksTable.createdAt to SortOrder.DESC)
            }
            ordered.map { rowToTask(it) }
        }

    override suspend fun findById(id: Int): Task? = newSuspendedTransaction {
        TasksTable.select { TasksTable.id eq id }
            .map { rowToTask(it) }
            .singleOrNull()
    }

    override suspend fun create(
        userId: Int,
        title: String,
        description: String?,
        priority: String,
        deadline: String?
    ): Task = newSuspendedTransaction {
        val now = LocalDateTime.now()
        val deadlineDt = deadline?.let { LocalDateTime.parse(it, formatter) }
        val id = TasksTable.insert {
            it[TasksTable.userId] = userId
            it[TasksTable.title] = title
            it[TasksTable.description] = description
            it[TasksTable.priority] = priority
            it[TasksTable.status] = "TODO"
            it[TasksTable.deadline] = deadlineDt
            it[TasksTable.createdAt] = now
            it[TasksTable.updatedAt] = now
        } get TasksTable.id

        Task(
            id = id,
            userId = userId,
            title = title,
            description = description,
            priority = priority,
            status = "TODO",
            deadline = deadline,
            createdAt = now.format(formatter),
            updatedAt = now.format(formatter)
        )
    }

    override suspend fun update(
        id: Int,
        title: String?,
        description: String?,
        priority: String?,
        status: String?,
        deadline: String?
    ): Task? = newSuspendedTransaction {
        val existing = TasksTable.select { TasksTable.id eq id }
            .singleOrNull() ?: return@newSuspendedTransaction null

        val now = LocalDateTime.now()
        val deadlineDt = deadline?.let { LocalDateTime.parse(it, formatter) }

        TasksTable.update({ TasksTable.id eq id }) {
            if (title != null) it[TasksTable.title] = title
            if (description != null) it[TasksTable.description] = description
            if (priority != null) it[TasksTable.priority] = priority
            if (status != null) it[TasksTable.status] = status
            if (deadline != null) it[TasksTable.deadline] = deadlineDt
            it[TasksTable.updatedAt] = now
        }

        TasksTable.select { TasksTable.id eq id }
            .map { rowToTask(it) }
            .singleOrNull()
    }

    override suspend fun delete(id: Int): Boolean = newSuspendedTransaction {
        val targetId = id
        TasksTable.deleteWhere { TasksTable.id eq targetId } > 0
    }
}
