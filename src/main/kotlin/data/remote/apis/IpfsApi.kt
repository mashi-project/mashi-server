package com.mashiverse.data.remote.apis

import com.mashiverse.utils.config.constants.MAX_REQUESTS
import com.mashiverse.utils.helpers.network.formatUrl
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.delay
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.nanoseconds

class IpfsApi(
    private val client: HttpClient
) {
    private val ipfsSemaphore = Semaphore(MAX_REQUESTS)
    private val rateLimitMutex = Mutex()
    private var lastRequestTime = 0L

    suspend fun getImageSrc(
        imageUrl: String,
        maxRetries: Int = 5
    ): ByteArray? {
        repeat(maxRetries.coerceAtLeast(0)) { attempt ->
            try {
                val result = ipfsSemaphore.withPermit {
                    waitForRateLimit()
                    val response = client.get(imageUrl.formatUrl())
                    when (response.status) {
                        HttpStatusCode.OK -> {
                            val bytes = response.bodyAsBytes()
                            if (isHtmlResponse(bytes)) null
                            else bytes
                        }

                        HttpStatusCode.NotFound -> return null
                        else -> null
                    }
                }

                if (result != null) {
                    return result
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println(
                    "Attempt ${attempt + 1} failed for $imageUrl: ${e.localizedMessage}"
                )
            }

            if (attempt < maxRetries - 1) {
                delay(retryDelay(attempt).milliseconds)
            }
        }

        return null
    }

    /**
     * Ensures at least 250ms between request starts.
     * Allows a maximum of 4 requests per second.
     */
    private suspend fun waitForRateLimit() {
        rateLimitMutex.withLock {

            val interval = 250_000_000L
            val now = System.nanoTime()

            val elapsed = now - lastRequestTime
            val remaining = interval - elapsed

            if (remaining > 0) {
                delay(remaining.nanoseconds)
            }

            lastRequestTime = System.nanoTime()
        }
    }

    /**
     * Exponential backoff with a maximum delay of 10 seconds.
     */
    private fun retryDelay(attempt: Int): Long {
        return (1000L * (1L shl attempt))
            .coerceAtMost(10_000L)
    }

    /**
     * Detects HTML responses returned by IPFS gateways.
     */
    private fun isHtmlResponse(bytes: ByteArray): Boolean {
        if (bytes.isEmpty()) return false

        val sample = bytes
            .take(50)
            .toByteArray()
            .decodeToString()
            .trim()
            .lowercase()

        return HTML_SIGNATURES.any(sample::startsWith)
    }

    private companion object {

        val HTML_SIGNATURES = listOf(
            "<!doctype",
            "<html",
            "<head"
        )
    }
}
