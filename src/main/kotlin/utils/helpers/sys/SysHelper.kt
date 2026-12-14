package com.mashiverse.utils.helpers.sys

import io.github.cdimascio.dotenv.dotenv
import java.io.IOException

fun executeCmd(vararg command: String) {
    try {
        val process = ProcessBuilder(*command).inheritIO().start()
        val exitCode = process.waitFor()
        if (exitCode != 0) {
            throw IOException("Command failed with exit code $exitCode: ${command.joinToString(" ")}")
        }
    } catch (e: Exception) {
        throw RuntimeException("Failed to run system command", e)
    }
}

fun getEnv(key: String, default: String? = null): String {
    return System.getenv(key)
        ?: dotenv()[key]
        ?: default
        ?: error("Missing environment variable: $key")
}