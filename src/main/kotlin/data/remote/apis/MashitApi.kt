package com.mashiverse.data.remote.apis

import com.mashiverse.data.remote.KtorClient
import com.mashiverse.utils.config.constants.MASHIT_BASE_URL
import data.remote.dto.MashupDto
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*

class MashitApi(val client: HttpClient) {

    suspend fun getMashup(wallet: String): MashupDto? {
        return try {
            val response: HttpResponse = client
                .get("$MASHIT_BASE_URL/api/mashers/latest") {
                    parameter("wallet", wallet)
                }

            val responseText = response.bodyAsText()
            if (responseText.contains("No mashups found")) null else {
                KtorClient.jsonDecoder.decodeFromString<MashupDto>(responseText)
            }
        } catch (e: Exception) {
            println("Error fetching mashup for wallet $wallet: ${e.localizedMessage}")
            null
        }
    }
}