package images.services

import com.mashiverse.data.models.composite.Composite
import com.mashiverse.data.models.img.ImageRes
import com.mashiverse.data.models.types.DownloadType
import com.mashiverse.data.remote.apis.MashitApi
import com.mashiverse.data.repos.ImageRepo
import com.mashiverse.utils.config.constants.MAX_GENERATIONS
import data.models.mappers.toMashup
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class ImageBalancer(
    private val mashitApi: MashitApi,
    private val imageRepo: ImageRepo,
) {
    private val imageSemaphore = Semaphore(MAX_GENERATIONS)

    suspend fun requestCompositeData(
        wallet: String,
        imageRes: ImageRes = ImageRes.NORMAL,
        downloadType: DownloadType,
    ): Composite? {
        return try {
            val input = mashitApi.getMashup(wallet)?.toMashup() ?: return null

            imageSemaphore.withPermit {
                imageRepo.getComposite(
                    mashup = input,
                    downloadType = downloadType,
                    wallet = wallet,
                    imageRes = imageRes,
                )
            }
        } catch (e: Exception) {
            println("Balancer Error: ${e.message}")
            null
        }
    }
}