package com.businessassistant

import com.businessassistant.database.DatabaseFactory
import com.businessassistant.di.configureKoin
import com.businessassistant.plugins.*
import io.github.cdimascio.dotenv.dotenv
import io.ktor.server.application.*

fun main(args: Array<String>): Unit = io.ktor.server.netty.EngineMain.main(args)

fun Application.module() {
    val dotenv = dotenv { ignoreIfMissing = true }

    configureSerialization()
    configureSecurity(dotenv)
    configureCORS()
    configureStatusPages()
    configureKoin(dotenv)
    DatabaseFactory.init(dotenv)
    configureRouting()
}
