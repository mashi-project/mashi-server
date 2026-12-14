package com.mashiverse.app.di

import com.mashiverse.app.di.modules.*
import org.koin.dsl.module

val appModule = module {

    includes(combinersModule)
    includes(daoModule)
    includes(networkModule)
    includes(repoModule)
    includes(serviceModule)
    includes(botModule)
    includes(firebaseModule)
}