package com.mashiverse.app.di.modules

import com.mashiverse.services.AnimService
import images.services.ImageBalancer
import org.koin.dsl.module

val serviceModule = module {

    single<AnimService> { AnimService() }
    single<ImageBalancer> { ImageBalancer() }
}