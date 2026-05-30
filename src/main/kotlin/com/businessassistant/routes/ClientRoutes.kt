package com.businessassistant.routes

import com.businessassistant.data.repositories.InteractionRepository
import com.businessassistant.services.ClientService
import com.businessassistant.services.ForbiddenException
import com.businessassistant.services.NotFoundException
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
data class CreateClientRequest(
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val company: String? = null,
    val notes: String? = null
)

@Serializable
data class UpdateClientRequest(
    val name: String? = null,
    val email: String? = null,
    val phone: String? = null,
    val company: String? = null,
    val notes: String? = null
)

@Serializable
data class CreateInteractionRequest(
    val type: String,
    val description: String,
    val aiSummary: String? = null
)

fun Route.clientRoutes() {
    val clientService by inject<ClientService>()
    val interactionRepository by inject<InteractionRepository>()

    authenticate("jwt-auth") {
        route("/clients") {
            get {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val clients = clientService.getAllClients(userId)
                call.respond(HttpStatusCode.OK, clients)
            }

            get("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid client id")
                val client = clientService.getClientById(id, userId)
                call.respond(HttpStatusCode.OK, client)
            }

            post {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val request = call.receive<CreateClientRequest>()
                val client = clientService.createClient(
                    userId = userId,
                    name = request.name,
                    email = request.email,
                    phone = request.phone,
                    company = request.company,
                    notes = request.notes
                )
                call.respond(HttpStatusCode.Created, client)
            }

            put("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid client id")
                val request = call.receive<UpdateClientRequest>()
                val client = clientService.updateClient(
                    id = id,
                    userId = userId,
                    name = request.name,
                    email = request.email,
                    phone = request.phone,
                    company = request.company,
                    notes = request.notes
                )
                call.respond(HttpStatusCode.OK, client)
            }

            delete("/{id}") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid client id")
                clientService.deleteClient(id, userId)
                call.respond(HttpStatusCode.NoContent)
            }

            get("/{id}/interactions") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid client id")
                // Verify ownership
                clientService.getClientById(id, userId)
                val interactions = interactionRepository.findAllByClient(id)
                call.respond(HttpStatusCode.OK, interactions)
            }

            post("/{id}/interactions") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val id = call.parameters["id"]?.toIntOrNull()
                    ?: throw ValidationException("Invalid client id")
                // Verify ownership
                clientService.getClientById(id, userId)
                val request = call.receive<CreateInteractionRequest>()
                if (request.type.isBlank()) throw ValidationException("Type cannot be blank")
                if (request.description.isBlank()) throw ValidationException("Description cannot be blank")
                val interaction = interactionRepository.create(
                    clientId = id,
                    userId = userId,
                    type = request.type,
                    description = request.description,
                    aiSummary = request.aiSummary
                )
                call.respond(HttpStatusCode.Created, interaction)
            }
        }
    }
}
