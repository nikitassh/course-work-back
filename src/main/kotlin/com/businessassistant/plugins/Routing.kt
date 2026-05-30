package com.businessassistant.plugins

import com.businessassistant.routes.*
import io.ktor.server.application.*
import io.ktor.server.routing.*

fun Application.configureRouting() {
    routing {
        route("/api") {
            authRoutes()
            taskRoutes()
            clientRoutes()
            meetingRoutes()
            analyticsRoutes()
            aiRoutes()
        }
    }
}
