package com.businessassistant.routes

import com.businessassistant.services.AiService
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
data class ParseTaskRequest(val text: String)

@Serializable
data class SummarizeRequest(val text: String)

@Serializable
data class GenerateLetterRequest(
    val clientName: String,
    val context: String,
    val tone: String = "formal"
)

fun Route.aiRoutes() {
    val aiService by inject<AiService>()

    authenticate("jwt-auth") {
        route("/ai") {
            post("/parse-task") {
                val request = call.receive<ParseTaskRequest>()
                if (request.text.isBlank()) throw ValidationException("Text cannot be blank")
                val result = aiService.parseTask(request.text)
                call.respond(HttpStatusCode.OK, result)
            }

            post("/summarize") {
                val request = call.receive<SummarizeRequest>()
                if (request.text.isBlank()) throw ValidationException("Text cannot be blank")
                val result = aiService.summarize(request.text)
                call.respond(HttpStatusCode.OK, result)
            }

            post("/generate-letter") {
                val request = call.receive<GenerateLetterRequest>()
                if (request.clientName.isBlank()) throw ValidationException("Client name cannot be blank")
                if (request.context.isBlank()) throw ValidationException("Context cannot be blank")
                val result = aiService.generateLetter(request.clientName, request.context, request.tone)
                call.respond(HttpStatusCode.OK, result)
            }
        }
    }
}
