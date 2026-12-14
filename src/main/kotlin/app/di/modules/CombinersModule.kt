package com.mashiverse.app.di.modules

import com.mashiverse.images.playwright.combiners.GifCombiner
import com.mashiverse.images.playwright.combiners.PngCombiner
import org.koin.dsl.module

val combinersModule = module {

    single<GifCombiner> { GifCombiner(get()) }
    single<PngCombiner> { PngCombiner(get()) }
}