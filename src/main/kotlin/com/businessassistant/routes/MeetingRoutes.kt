package com.businessassistant.routes

import com.businessassistant.services.MeetingService
import com.businessassistant.services.ValidationException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.request.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.koin.ktor.ext.inject

@Serializable
data class CreateMeetingRequest(
    val title: String,
    val description: String? = null,
    val clientId: Int? = null,
    val startTime: String,
    val endTime: String? = null
)

@Serializable
data class UpdateMeetingRequest(
    val title: String? = null,
    val description: String? = null,
    val clientId: Int? = null,
    val startTime: String? = null,
    val endTime: String? = null
)

fun Route.meetingRoutes() {
    val meetingService by inject<MeetingService>()

    authenticate("jwt-auth") {
        route("/meetings") {
            get {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val date = call.request.queryParameters["date"]
                val from = call.request.queryParameters["from"]
                val to = call.request.queryParameters["to"]
                val meetings = meetingService.getAllMeetings(userId, date, from, to)
                call.respond(HttpStatusCode.OK, meetings)
            }

            post {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val request = call.receive<CreateMeetingRequest>()
                val meeting = meetingService.createMeeting(
                    userId = userId,
                    clientId = request.clientId,
                    title = request.title,
                    description = request.description,
                    startTime = request.startTime,
                    endTime = request.endTime
                )
                call.respond(HttpStatusCode.Created, meeting)
            }

            put("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid meeting id")
                val request = call.receive<UpdateMeetingRequest>()
                val meeting = meetingService.updateMeeting(
                    id = id,
                    userId = userId,
                    title = request.title,
                    description = request.description,
                    clientId = request.clientId,
                    startTime = request.startTime,
                    endTime = request.endTime
                )
                call.respond(HttpStatusCode.OK, meeting)
            }

            delete("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid meeting id")
                meetingService.deleteMeeting(id, userId)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
