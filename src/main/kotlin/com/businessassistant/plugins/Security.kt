package com.businessassistant.plugins

import com.auth0.jwt.JWT
import com.auth0.jwt.algorithms.Algorithm
import io.github.cdimascio.dotenv.Dotenv
import io.ktor.server.application.*
import io.ktor.server.auth.*
import io.ktor.server.auth.jwt.*

fun Application.configureSecurity(dotenv: Dotenv) {
    val jwtSecret = dotenv["JWT_SECRET"]
    val jwtIssuer = dotenv["JWT_ISSUER"]
    val jwtAudience = dotenv["JWT_AUDIENCE"]

    install(Authentication) {
        jwt("jwt-auth") {
            realm = "business-assistant"
            verifier(
                JWT.require(Algorithm.HMAC256(jwtSecret))
                    .withIssuer(jwtIssuer)
                    .withAudience(jwtAudience)
                    .build()
            )
            validate { credential ->
                val userId = credential.payload.getClaim("userId").asInt()
                if (userId != null) {
                    JWTPrincipal(credential.payload)
                } else {
                    null
                }
            }
        }
    }
}
