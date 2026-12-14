package com.mashiverse.app.di.modules

import com.mashiverse.discord.MashiBot
import com.mashiverse.discord.modules.MashupCmds
import com.mashiverse.discord.modules.WalletCmds
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import org.koin.core.qualifier.named
import org.koin.dsl.module

val botModule = module {

    single<CoroutineScope>(named("botScope")) {
        CoroutineScope(SupervisorJob() + Dispatchers.IO)
    }

    single<MashupCmds>(createdAtStart = true) {
        MashupCmds(
            kord = get(),
            userDao = get(),
            imageBalancer = get()
        )
    }

    single<WalletCmds>(createdAtStart = true) {
        WalletCmds(
            kord = get(),
            userDao = get(),
        )
    }

    single<MashiBot> {
        MashiBot(
            kord = get(),
            scope = get(named("botScope")),
            ipfsApi = get(),
            userDao = get(),
            animDetector = get(),
            imageBalancer = get(),
        )
    }
}