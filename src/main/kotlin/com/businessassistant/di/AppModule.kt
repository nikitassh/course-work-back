package com.businessassistant.di

import com.businessassistant.data.repositories.*
import com.businessassistant.services.*
import io.github.cdimascio.dotenv.Dotenv
import io.ktor.server.application.*
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureKoin(dotenv: Dotenv) {
    install(Koin) {
        slf4jLogger()
        modules(appModule(dotenv))
    }
}

fun appModule(dotenv: Dotenv) = module {
    single<UserRepository> { UserRepositoryImpl() }
    single<TaskRepository> { TaskRepositoryImpl() }
    single<ClientRepository> { ClientRepositoryImpl() }
    single<InteractionRepository> { InteractionRepositoryImpl() }
    single<MeetingRepository> { MeetingRepositoryImpl() }
    single { AuthService(get(), dotenv) }
    single { TaskService(get()) }
    single { ClientService(get()) }
    single { MeetingService(get()) }
    single { AiService(dotenv) }
}
