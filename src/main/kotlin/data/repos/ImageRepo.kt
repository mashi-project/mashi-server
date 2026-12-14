package com.mashiverse.data.repos

import com.mashiverse.app.db.daos.ImageDao
import com.mashiverse.data.models.composite.Composite
import com.mashiverse.data.models.img.ImageDetails
import com.mashiverse.data.models.img.ImageRes
import com.mashiverse.data.models.mashup.Asset
import com.mashiverse.data.models.mashup.Colors
import com.mashiverse.data.models.mashup.Mashup
import com.mashiverse.data.models.types.DownloadType
import com.mashiverse.data.models.types.ImageType
import com.mashiverse.data.remote.apis.IpfsApi
import com.mashiverse.images.playwright.combiners.AnimCombiner
import com.mashiverse.images.playwright.combiners.CompositeCombiner
import com.mashiverse.utils.helpers.converters.SvgConverter
import com.mashiverse.utils.helpers.converters.convertToWebp
import com.mashiverse.utils.helpers.image.getAssetOrder
import com.mashiverse.utils.helpers.image.getImageType
import com.mashiverse.utils.helpers.image.getMime
import com.mashiverse.utils.helpers.image.replaceColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.withContext

class ImageRepo(
    private val animCombiner: AnimCombiner,
    private val compositeCombiner: CompositeCombiner,
    private val imageDao: ImageDao,
    private val ipfsApi: IpfsApi
) {
    suspend fun getAsset(asset: Asset, colors: Colors): ImageDetails {
        return withContext(Dispatchers.IO) {
            val name = asset.name.lowercase()
            val url = asset.image
            try {
                val imageId = url.split("/").last()

                var data = imageDao.getImage(imageId)
                var imageType = imageDao.getImageType(imageId)

                if (data == null || imageType == null) {
                    println("Fetching from IPFS: $url")
                    val rawData = ipfsApi.getImageSrc(url) ?: run {
                        System.err.println("❌ IPFS returned null for: $url")
                        return@withContext ImageDetails(imageType = ImageType.UNKNOWN)
                    }

                    imageType = getImageType(rawData)
                    if (imageType == ImageType.UNKNOWN) {
                        System.err.println("❌ Unknown image type detected for: $url")
                        return@withContext ImageDetails(imageType = ImageType.UNKNOWN)
                    }

                    var storageData = rawData
                    var storageType = imageType

                    if (imageType == ImageType.SVG) {
                        try {
                            storageData = SvgConverter.processSvg(rawData)
                        } catch (e: Exception) {
                            System.err.println("❌ SVG correction failed for $url: ${e.message}")
                        }
                    } else if (imageType != ImageType.WEBP) {
                        try {
                            storageData = convertToWebp(rawData, imageType)
                            storageType = ImageType.WEBP
                        } catch (e: Exception) {
                            System.err.println("❌ WebP conversion failed for $url: ${e.message}")
                        }
                    }

                    imageDao.addImage(imageId, storageData, storageType)
                    data = storageData
                    imageType = storageType
                }

                if (imageType == ImageType.SVG) {
                    data = data.replaceColors(
                        body = colors.base, eyes = colors.eyes, hair = colors.hair
                    )
                }

                ImageDetails(name = name, data = data, imageType = imageType)
            } catch (e: Exception) {
                System.err.println("💥 Failed to process asset [$name] from $url: ${e.message}")
                e.printStackTrace() // Prints full stack trace so you see the exact line causing the failure
                ImageDetails(imageType = ImageType.UNKNOWN)
            }
        }
    }

    suspend fun getComposite(
        mashup: Mashup,
        downloadType: DownloadType = DownloadType.PNG,
        wallet: String? = null,
        imageRes: ImageRes = ImageRes.NORMAL
    ): Composite? = withContext(Dispatchers.IO) {
        val assets = mashup.traits
        val colors = mashup.colors

        if (assets.isEmpty()) return@withContext null

        val assetJobs = assets.map { asset -> async { getAsset(asset, colors) } }
        val images = assetJobs.awaitAll().filter { it.imageType != ImageType.UNKNOWN }

        // Layers in draw order. Missing/failed layers are skipped. The (mime, bytes) pair is built
        // straight from the layer itself; the old lookup by comparing byte arrays was O(n²) and could
        // pick the wrong layer when two layers had identical bytes.
        val traitsWithMime: List<Pair<String, ByteArray>> = getAssetOrder().mapNotNull { name ->
            val image = images.firstOrNull { it.name == name } ?: return@mapNotNull null
            val mime = getMime(image.imageType)
            val data = image.data ?: return@mapNotNull null
            mime to data
        }

        if (traitsWithMime.isEmpty()) return@withContext null

        // 1. PNG: in-memory pipeline, zero disk writes
        if (downloadType == DownloadType.PNG) {
            val bytes = compositeCombiner.generateComposite(traitsWithMime, wallet = wallet)
            return@withContext Composite(bytes = bytes, length = bytes.size.toLong())
        }

        // 2. GIF: the combiner takes the raw layers, manages its own temp files and returns the bytes.
        val bytes = animCombiner.generateAnim(traitsWithMime, wallet = wallet, imageRes = imageRes)
        Composite(bytes = bytes, length = bytes.size.toLong())
    }

    /**
     * Backward-compatible helper returning ByteArray.
     */
    suspend fun getImage(
        mashup: Mashup,
        downloadType: DownloadType = DownloadType.PNG,
    ): ByteArray? {
        return getComposite(mashup, downloadType, imageRes = ImageRes.MEDIUM)?.bytes
    }
}