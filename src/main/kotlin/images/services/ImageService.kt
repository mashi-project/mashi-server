package images.services

import com.mashiverse.utils.configs.imageSemaphore
import com.mashiverse.data.models.img.ImageRes
import com.mashiverse.data.models.mashup.Mashup
import com.mashiverse.data.remote.apis.MashitApi
import com.mashiverse.data.repos.ImageRepo
import com.mashiverse.data.models.types.DownloadType
import data.models.mappers.toMashup
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withContext
import org.koin.core.component.KoinComponent
import org.koin.core.component.inject

class ImageService : KoinComponent {
    private val imageRepo by inject<ImageRepo>()

    /**
     * Retrieves the composite image as a ByteArray along with its content length.
     * Prevents stream truncation and race conditions during upload.
     */
    suspend fun requestCompositeData(
        wallet: String? = null,
        mashup: Mashup? = null,
        imageRes: ImageRes = ImageRes.NORMAL,
        downloadType: DownloadType,
    ): Pair<ByteArray, Long>? {
        return withContext(Dispatchers.IO) {
            try {
                val input = when {
                    wallet != null -> MashitApi().getMashup(wallet)?.toMashup()
                    mashup != null -> mashup
                    else -> return@withContext null
                } ?: return@withContext null

                imageSemaphore.withPermit {
                    imageRepo.getImageData(
                        mashup = input,
                        downloadType = downloadType,
                        wallet = wallet,
                        imageRes = imageRes,
                    )
                }
            } catch (e: Exception) {
                println("❌ Balancer Error: ${e.message}")
                null
            }
        }
    }
}