package com.businessassistant.routes

import com.businessassistant.services.TaskService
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
data class CreateTaskRequest(
    val title: String,
    val description: String? = null,
    val priority: String = "MEDIUM",
    val deadline: String? = null
)

@Serializable
data class UpdateTaskRequest(
    val title: String? = null,
    val description: String? = null,
    val priority: String? = null,
    val status: String? = null,
    val deadline: String? = null
)

fun Route.taskRoutes() {
    val taskService by inject<TaskService>()

    authenticate("jwt-auth") {
        route("/tasks") {
            get {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val status = call.request.queryParameters["status"]
                val priority = call.request.queryParameters["priority"]
                val sort = call.request.queryParameters["sort"]
                val tasks = taskService.getAllTasks(userId, status, priority, sort)
                call.respond(HttpStatusCode.OK, tasks)
            }

            get("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid task id")
                val task = taskService.getTaskById(id, userId)
                call.respond(HttpStatusCode.OK, task)
            }

            post {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val request = call.receive<CreateTaskRequest>()
                val task = taskService.createTask(
                    userId = userId,
                    title = request.title,
                    description = request.description,
                    priority = request.priority,
                    deadline = request.deadline
                )
                call.respond(HttpStatusCode.Created, task)
            }

            put("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid task id")
                val request = call.receive<UpdateTaskRequest>()
                val task = taskService.updateTask(
                    id = id,
                    userId = userId,
                    title = request.title,
                    description = request.description,
                    priority = request.priority,
                    status = request.status,
                    deadline = request.deadline
                )
                call.respond(HttpStatusCode.OK, task)
            }

            delete("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid task id")
                taskService.deleteTask(id, userId)
                call.respond(HttpStatusCode.NoContent)
            }
        }
    }
}
