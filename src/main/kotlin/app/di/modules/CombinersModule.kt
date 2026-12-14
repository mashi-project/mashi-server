package com.mashiverse.app.di.modules

import com.mashiverse.images.playwright.combiners.AnimCombiner
import com.mashiverse.images.playwright.combiners.CompositeCombiner
import org.koin.dsl.module

val combinersModule = module {

    single<AnimCombiner> { AnimCombiner() }
    single<CompositeCombiner> { CompositeCombiner() }
}