package com.mashiverse.app.di

import com.mashiverse.utils.config.constants.DISCORD_TOKEN
import dev.kord.core.Kord
import io.ktor.server.application.*
import kotlinx.coroutines.runBlocking
import org.koin.dsl.module
import org.koin.ktor.plugin.Koin
import org.koin.logger.slf4jLogger

fun Application.configureKoin() {

    val kord = runBlocking { Kord(DISCORD_TOKEN) }
    install(Koin) {
        slf4jLogger()
        modules(
            module { single<Kord> { kord } },
            appModule
        )
    }
}
