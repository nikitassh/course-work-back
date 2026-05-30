package com.businessassistant.routes

import com.businessassistant.services.AuthService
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
data class RegisterRequest(val email: String, val password: String, val name: String)

@Serializable
data class LoginRequest(val email: String, val password: String)

@Serializable
data class AuthResponse(val token: String, val user: UserDto)

@Serializable
data class UserDto(val id: Int, val email: String, val name: String)

fun Route.authRoutes() {
    val authService by inject<AuthService>()

    route("/auth") {
        post("/register") {
            val request = call.receive<RegisterRequest>()
            val (token, user) = authService.register(request.email, request.password, request.name)
            call.respond(
                HttpStatusCode.Created,
                AuthResponse(
                    token = token,
                    user = UserDto(id = user.id, email = user.email, name = user.name)
                )
            )
        }

        post("/login") {
            val request = call.receive<LoginRequest>()
            val (token, user) = authService.login(request.email, request.password)
            call.respond(
                HttpStatusCode.OK,
                AuthResponse(
                    token = token,
                    user = UserDto(id = user.id, email = user.email, name = user.name)
                )
            )
        }

        authenticate("jwt-auth") {
            get("/me") {
                val principal = call.principal<JWTPrincipal>()
                val userId = principal?.payload?.getClaim("userId")?.asInt()
                    ?: throw ValidationException("Invalid token")
                val user = authService.getUserById(userId)
                call.respond(HttpStatusCode.OK, UserDto(id = user.id, email = user.email, name = user.name))
            }
        }
    }
}
