package com.mashiverse.app.di.modules

import com.mashiverse.data.repos.ImageRepo
import org.koin.dsl.module

val repoModule = module {

    single<ImageRepo> {
        ImageRepo(
            get(),
            get(),
            get(),
            get()
        )
    }
}