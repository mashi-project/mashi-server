package com.mashiverse.app.di.modules

import com.mashiverse.services.AnimDetector
import images.services.ImageBalancer
import org.koin.dsl.module

val serviceModule = module {

    single<AnimDetector> { AnimDetector(get()) }
    single<ImageBalancer> { ImageBalancer(get(), get()) }
}