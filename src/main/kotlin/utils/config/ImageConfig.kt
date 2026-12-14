package com.mashiverse.utils.configs


import kotlinx.coroutines.sync.Semaphore

// GIF
const val GIF_WIDTH = (552 * 1.5).toInt()
const val GIF_HEIGHT = (736 * 1.5).toInt()
const val GIF_TRAIT_WIDTH = (380 * 1.5).toInt()
const val GIF_TRAIT_HEIGHT = (600 * 1.5).toInt()
const val PLAYBACK_FPS = 15

const val SMALL_GIF_WIDTH = 552
const val SMALL_GIF_HEIGHT = 736
const val SMALL_GIF_TRAIT_WIDTH = 380
const val SMALL_GIF_TRAIT_HEIGHT = 600

const val XS_GIF_WIDTH = (552 * 0.75).toInt()
const val XS_GIF_HEIGHT = (736 * 0.75).toInt()
const val XS_GIF_TRAIT_WIDTH = (380 * 0.75).toInt()
const val XS_GIF_TRAIT_HEIGHT = (600 * 0.75).toInt()

const val XSS_GIF_WIDTH = (552 * 0.5).toInt()
const val XSS_GIF_HEIGHT = (736 * 0.5).toInt()
const val XSS_GIF_TRAIT_WIDTH = (380 * 0.5).toInt()
const val XSS_GIF_TRAIT_HEIGHT = (600 * 0.5).toInt()

// PNG
const val PNG_WIDTH = (552 * 1.5).toInt()
const val PNG_HEIGHT = (736 * 1.5).toInt()
const val PNG_TRAIT_WIDTH = (380 * 1.5).toInt()
const val PNG_TRAIT_HEIGHT = (600 * 1.5).toInt()

// Other
const val MAX_GENERATIONS = 10
val imageSemaphore = Semaphore(MAX_GENERATIONS)
val LAYER_ORDER = listOf(
    "background",
    "hair_back",
    "cape",
    "bottom",
    "upper",
    "head",
    "eyes",
    "hair_front",
    "hat",
    "left_accessory",
    "right_accessory"
)