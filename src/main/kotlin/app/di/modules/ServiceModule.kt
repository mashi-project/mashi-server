package com.mashiverse.app.di.modules

import com.mashiverse.services.AnimService
import images.services.ImageService
import org.koin.dsl.module

val serviceModule = module {

    single<AnimService> { AnimService() }
    single<ImageService> { ImageService() }
}