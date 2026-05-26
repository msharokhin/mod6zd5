package com.example.module6task4

import com.example.module6task4.data.database.DatabaseFactory
import com.example.module6task4.di.appModule
import com.example.module6task4.plugins.*
import com.example.module6task4.routing.auth.authRoutes
import com.example.module6task4.routing.configureRouting
import com.example.module6task4.routing.prizes.prizeRoutes
import com.example.module6task4.routing.user.userRoutes
import io.ktor.server.application.*
import io.ktor.server.engine.*
import io.ktor.server.netty.*
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun main() {
    embeddedServer(Netty, port = 8080, host = "0.0.0.0", module = Application::module)
        .start(wait = true)
}

fun Application.module() {
    val dbUrl      = "jdbc:postgresql://ep-lingering-tooth-an7r4o1u-pooler.c-6.us-east-1.aws.neon.tech/neondb?sslmode=require"
    val dbUser     = "neondb_owner"
    val dbPassword = "npg_gire7AuxB0jk"

    // Инициализируем БД
    DatabaseFactory.init(dbUrl, dbUser, dbPassword)

    install(Koin) {
        slf4jLogger()
        modules(appModule)
    }

    // Остальные плагины
    configureContentNegotiation()
    configureCallLogging()
    configureCORS()
    configureStatusPages()
    configureAuthentication()

    configureRouting()
    authRoutes()
    prizeRoutes()
    userRoutes()
}