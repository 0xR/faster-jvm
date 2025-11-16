package com.example

import io.ktor.server.application.*

fun main(args: Array<String>) {
    io.ktor.server.netty.EngineMain.main(args)
}

fun Application.module() {
    configureSerialization()
    configureDatabases()
    configureRouting()
    
    // Initialize user repository and configure user routes
    val userRepository = PostgresUserRepository()
    configureUserRouting(userRepository)
}
