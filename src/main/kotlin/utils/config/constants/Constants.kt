package com.mashiverse.utils.config.constants

import com.mashiverse.utils.helpers.sys.getEnv


// Discord
const val RELEASES_CHANNEL_ID = 1517570340128161813
const val APPROVALS_CHANNEL_ID = 1471544962632913181
const val TEST_CHANNEL_ID = 1428716774035030109
const val MASHUPS_CHANNEL_ID = 1419703061991133204

const val RELEASES_ROLE_ID = 1420043943319437312
const val APPROVALS_ROLE_ID = 1471545011437830301

val DISCORD_TOKEN = getEnv("DISCORD_TOKEN")

// Postgres
val POSTGRES_URI = getEnv("POSTGRES_URI")
val POSTGRES_USER = getEnv("POSTGRES_USER")
val POSTGRES_PASSWORD = getEnv("POSTGRES_PASSWORD")
val POSTGRES_DB = getEnv("POSTGRES_DB")

// Remote
const val MASHIT_BASE_URL = "https://avatar-artists-guild.web.app"

// Image
const val DEFAULT_IMG_WIDTH = 552
const val DEFAULT_IMG_HEIGHT = 736
const val DEFAULT_TRAIT_WIDTH = 380
const val DEFAULT_TRAIT_HEIGHT = 600

const val PLAYBACK_FPS = 15.0
const val MIN_DURATION_SEC = 5.0
const val MAX_UPLOAD_BYTES = (24.5 * 1024 * 1024).toLong()

// Combiner
const val MAX_GENERATIONS = 6

const val GIFSICLE_LOSSY = 80
const val GIFSICLE_OPTIMIZE_LEVEL = "-O3"

const val BACK_KEY_HEX = "111214"
const val BACK_KEY_SIMILARITY = "0.0001"

// Converters
const val MAX_WIDTH = (DEFAULT_IMG_WIDTH * 1.5).toInt()
const val MAX_HEIGHT = (DEFAULT_IMG_HEIGHT * 1.5).toInt()

const val CONVERT_TIMEOUT_SEC = 120L

// Network
const val MAX_REQUESTS = 4