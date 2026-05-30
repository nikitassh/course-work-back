package com.businessassistant.routes

import com.businessassistant.data.repositories.ClientRepository
import com.businessassistant.data.repositories.InteractionRepository
import com.businessassistant.data.repositories.TaskRepository
import com.businessassistant.services.ValidationException
import io.ktor.http.*
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*
import io.ktor.server.response.*
import io.ktor.server.routing.*
import kotlinx.serialization.Serializable
import org.koin.ktor.ext.inject
import java.time.LocalDateTime

@Serializable
data class TaskAnalyticsResponse(
    val total: Int,
    val done: Int,
    val inProgress: Int,
    val todo: Int,
    val overdue: Int,
    val completionRate: Double
)

@Serializable
data class ClientActivityItem(
    val clientId: Int,
    val clientName: String,
    val interactionsCount: Int
)

@Serializable
data class ClientAnalyticsResponse(
    val totalClients: Int,
    val mostActive: List<ClientActivityItem>,
    val totalInteractions: Int
)

fun Route.analyticsRoutes() {
    val taskRepository by inject<TaskRepository>()
    val clientRepository by inject<ClientRepository>()
    val interactionRepository by inject<InteractionRepository>()

    authenticate("jwt-auth") {
        route("/analytics") {
            get("/tasks") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")

                val allTasks = taskRepository.findAllByUser(userId)
                val now = LocalDateTime.now()

                val total = allTasks.size
                val done = allTasks.count { it.status == "DONE" }
                val inProgress = allTasks.count { it.status == "IN_PROGRESS" }
                val todo = allTasks.count { it.status == "TODO" }
                val overdue = allTasks.count { task ->
                    task.deadline != null &&
                    task.status != "DONE" &&
                    LocalDateTime.parse(task.deadline) < now
                }
                val completionRate = if (total > 0) done.toDouble() / total.toDouble() else 0.0

                call.respond(
                    HttpStatusCode.OK,
                    TaskAnalyticsResponse(
                        total = total,
                        done = done,
                        inProgress = inProgress,
                        todo = todo,
                        overdue = overdue,
                        completionRate = completionRate
                    )
                )
            }

            get("/clients") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")

                val clients = clientRepository.findAllByUser(userId)
                val totalClients = clients.size

                val activityItems = mutableListOf<ClientActivityItem>()
                var totalInteractions = 0

                for (client in clients) {
                    val interactions = interactionRepository.findAllByClient(client.id)
                    val count = interactions.size
                    totalInteractions += count
                    activityItems.add(
                        ClientActivityItem(
                            clientId = client.id,
                            clientName = client.name,
                            interactionsCount = count
                        )
                    )
                }

                val mostActive = activityItems
                    .sortedByDescending { it.interactionsCount }
                    .take(10)

                call.respond(
                    HttpStatusCode.OK,
                    ClientAnalyticsResponse(
                        totalClients = totalClients,
                        mostActive = mostActive,
                        totalInteractions = totalInteractions
                    )
                )
            }
        }
    }
}
