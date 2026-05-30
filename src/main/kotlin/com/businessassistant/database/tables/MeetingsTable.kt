package com.businessassistant.database.tables

import org.jetbrains.exposed.sql.Table
import org.jetbrains.exposed.sql.javatime.datetime
import java.time.LocalDateTime

object MeetingsTable : Table("meetings") {
    val id = integer("id").autoIncrement()
    val userId = integer("user_id").references(UsersTable.id)
    val clientId = integer("client_id").references(ClientsTable.id).nullable()
    val title = varchar("title", 500)
    val description = text("description").nullable()
    val startTime = datetime("start_time")
    val endTime = datetime("end_time").nullable()
    val createdAt = datetime("created_at").default(LocalDateTime.now())

    override val primaryKey = PrimaryKey(id)
}
