package com.businessassistant.database.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object TasksTable : Table("tasks") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(UsersTable.id)
    val title = varchar("title", 500)
    val description = text("description").nullable()
    val priority = varchar("priority", 20).default("MEDIUM")
    val status = varchar("status", 20).default("TODO")
    val deadline = datetime("deadline").nullable()
    val createdAt = datetime("created_at").default(LocalDateTime.now())
    val updatedAt = datetime("updated_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}
