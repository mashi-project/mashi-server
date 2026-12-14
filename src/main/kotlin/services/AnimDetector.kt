package com.mashiverse.services

import com.mashiverse.data.models.mappers.getAssets
import com.mashiverse.data.models.mashup.Asset
import com.mashiverse.data.remote.apis.IpfsApi
import com.mashiverse.data.remote.dto.NotifyDto
import com.mashiverse.utils.helpers.image.isImageAnimated
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class AnimDetector(private val ipfsApi: IpfsApi) {
    suspend fun isAnimated(notifyDto: NotifyDto): Boolean {
        return try {
            val assets: List<Asset> = notifyDto.getAssets().distinctBy { it.image }
            if (assets.isEmpty()) return false

            val bytes: List<ByteArray> = coroutineScope {
                assets.map { asset ->
                    async {
                        ipfsApi.getImageSrc(imageUrl = asset.image, maxRetries = 5)
                    }
                }.awaitAll().filterNotNull()
            }

            bytes.any { isImageAnimated(bytes = it).isAnimated }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Anim Detector Error: ${e.message}")
            false
        }
    }
}