package com.businessassistant.database.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object InteractionsTable : Table("interactions") {
    val id = integer("id").autoIncrement()
    val clientId = integer("client_id").references(ClientsTable.id)
    val userId = integer("user_id").references(UsersTable.id)
    val type = varchar("type", 50)
    val description = text("description")
    val aiSummary = text("ai_summary").nullable()
    val createdAt = datetime("created_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}
