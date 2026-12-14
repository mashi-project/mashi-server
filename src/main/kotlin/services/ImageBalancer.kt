package images.services

import com.mashiverse.data.models.composite.Composite
import com.mashiverse.data.models.img.ImageRes
import com.mashiverse.data.models.mappers.getAssets
import com.mashiverse.data.models.mashup.Colors
import com.mashiverse.data.models.mashup.Mashup
import com.mashiverse.data.models.types.DownloadType
import com.mashiverse.data.remote.apis.MashitApi
import com.mashiverse.data.remote.dto.NotifyDto
import com.mashiverse.data.repos.ImageRepo
import com.mashiverse.utils.config.constants.MAX_GENERATIONS
import data.models.mappers.toMashup
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

class ImageBalancer(
    private val mashitApi: MashitApi,
    private val imageRepo: ImageRepo,
) {
    private val imageSemaphore = Semaphore(MAX_GENERATIONS)

    private suspend fun getComposite(
        mashup: Mashup,
        downloadType: DownloadType,
        wallet: String? = null,
        imageRes: ImageRes = ImageRes.SMALL,
    ): Composite? = imageSemaphore.withPermit {
        imageRepo.getComposite(
            mashup = mashup,
            downloadType = downloadType,
            wallet = wallet,
            imageRes = imageRes,
        )
    }


    suspend fun queueComposite(
        wallet: String,
        imageRes: ImageRes = ImageRes.NORMAL,
        downloadType: DownloadType,
    ): Composite? {
        return try {
            val input = mashitApi.getMashup(wallet)?.toMashup() ?: return null
            getComposite(
                mashup = input,
                wallet = wallet,
                imageRes = imageRes,
                downloadType = downloadType,
            )
        } catch (e: Exception) {
            println("Balancer Error: ${e.message}")
            null
        }
    }

    suspend fun queueAnim(notifyDto: NotifyDto): ByteArray? {
        return try {
            val assets = notifyDto.getAssets()
            val colors = Colors(
                base = "#A15A05",
                eyes = "#C9C937",
                hair = "#8E8EC1"
            )
            val mashup = Mashup(colors = colors, traits = assets)

            getComposite(
                mashup = mashup,
                downloadType = DownloadType.GIF
            )?.bytes
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Balancer Error: ${e.message}")
            null
        }
    }
}