package com.mashiverse.discord

import com.mashiverse.app.db.daos.UserDao
import com.mashiverse.configs.*
import com.mashiverse.data.models.img.ImageRes
import com.mashiverse.data.models.types.DownloadType
import com.mashiverse.data.remote.apis.IpfsApi
import com.mashiverse.data.remote.dto.NotifyDto
import com.mashiverse.discord.modules.*
import com.mashiverse.services.AnimService
import com.mashiverse.utils.config.constants.TEST_CHANNEL_ID
import com.mashiverse.utils.configs.APPROVALS_CHANNEL_ID
import com.mashiverse.utils.configs.APPROVALS_ROLE_ID
import com.mashiverse.utils.configs.MASHUPS_CHANNEL_ID
import com.mashiverse.utils.configs.RELEASES_CHANNEL_ID
import com.mashiverse.utils.configs.RELEASES_ROLE_ID
import dev.kord.common.Color
import dev.kord.common.entity.Snowflake
import dev.kord.core.Kord
import dev.kord.core.behavior.channel.createMessage
import dev.kord.core.entity.Message
import dev.kord.core.entity.ReactionEmoji
import dev.kord.core.entity.channel.TextChannel
import dev.kord.gateway.Intent
import dev.kord.gateway.Intents
import dev.kord.gateway.PrivilegedIntent
import dev.kord.rest.builder.message.allowedMentions
import dev.kord.rest.builder.message.embed
import dev.kord.rest.request.KtorRequestException
import images.services.ImageService
import io.ktor.client.request.forms.*
import io.ktor.utils.io.*
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.random.Random

@OptIn(PrivilegedIntent::class)
class MashiBot(
    private val kord: Kord,
    private val scope: CoroutineScope,
    private val ipfsApi: IpfsApi,
    private val userDao: UserDao,
    private val animService: AnimService,
    private val imageService: ImageService,
) {
    fun start(){
        scope.launch {
            kord.login {
                intents = Intents {
                    +Intent.Guilds
                    +Intent.GuildMembers
                    +Intent.GuildMessageReactions
                }
            }
        }
    }

    /** Converts ipfs://CID/path into a public gateway URL. */
    private fun ipfsToGatewayUrl(
        ipfsUrl: String,
        gateway: String = "https://round-peach-hippopotamus.myfilebase.com/ipfs/"
    ): String =
        gateway + ipfsUrl.removePrefix("ipfs://")

    private suspend fun reportToTestChannel(message: String) {
        try {
            kord.getChannelOf<TextChannel>(Snowflake(TEST_CHANNEL_ID))?.createMessage(message.take(1900))
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Failed to report to test channel: ${e::class.simpleName}: ${e.message}")
        }
    }

    fun notify(data: NotifyDto, isRelease: Boolean = true) = scope.launch {
        try {
            val channelId = Snowflake(if (isRelease) RELEASES_CHANNEL_ID else APPROVALS_CHANNEL_ID)
            val channel = kord.getChannelOf<TextChannel>(channelId) ?: run {
                reportToTestChannel("Notify: channel $channelId not found for ${data.docId}")
                return
            }
            val roleId = Snowflake(if (isRelease) RELEASES_ROLE_ID else APPROVALS_ROLE_ID)

            // 1. Try to get the image bytes (generated GIF or static composite)
            var bytes: ByteArray? = null
            var fileName = "embed_image.png"

            try {
                val isAnyAnimated = animService.checkIfAnyAnimated(data)

                if (isAnyAnimated) {
                    bytes = animService.generateAnim(data)
                    fileName = "embed_image.gif"
                }

                // Static case, or the animation failed: fall back to the composite
                if (bytes == null) {
                    bytes = ipfsApi.getImageSrc(imageUrl = data.assets.composite, maxRetries = 5)
                    fileName = "embed_image.png"
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                println("Error generating media for ${data.docId}: ${e::class.simpleName}: ${e.message}")
                e.printStackTrace()
            }

            // 2. Send the message (attachment if we have bytes, otherwise gateway URL)
            val imageBytes = bytes
            if (imageBytes == null) {
                println("No image bytes for docId=${data.docId}, falling back to gateway URL")
                reportToTestChannel(
                    "Notify: image fetch failed for ${data.docId} (${data.title}), used gateway fallback"
                )
            }

            channel.createMessage {
                content = "<@&$roleId>"

                if (imageBytes != null) {
                    addFile(
                        name = fileName,
                        contentProvider = ChannelProvider(size = imageBytes.size.toLong()) {
                            ByteReadChannel(imageBytes)
                        }
                    )
                }

                embed {
                    val builtEmbed = getNotifyEmbed(data, isRelease = isRelease)
                    title = builtEmbed.title
                    url = builtEmbed.url
                    color = builtEmbed.color
                    image = if (imageBytes != null) {
                        "attachment://$fileName"
                    } else {
                        ipfsToGatewayUrl(data.assets.composite)
                    }
                    footer = builtEmbed.footer
                    fields = builtEmbed.fields
                }

                allowedMentions {
                    roles.add(roleId)
                }
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("Notify failed for ${data.docId}: ${e::class.simpleName}: ${e.message}")
            e.printStackTrace()
            reportToTestChannel("Notify: ${e::class.simpleName}: ${e.message} for $data")
        }
    }

    fun sendMashup(data: Pair<ByteArray, Long>?, downloadType: DownloadType, wallet: String) = scope.launch {
        try {
            val channelId = Snowflake(MASHUPS_CHANNEL_ID)
            val channel = kord.getChannelOf<TextChannel>(channelId) ?: return

            val userIdLong = userDao.getIdByWallet(wallet) ?: return
            val userId = Snowflake(userIdLong)
            val user = kord.getUser(userId) ?: return

            val ext = if (downloadType == DownloadType.PNG) ".png" else ".gif"
            val filename = "composite$ext"

            suspend fun post(bytes: ByteArray, size: Long): Message {
                val channelProvider = ChannelProvider(size) { ByteReadChannel(bytes) }

                return channel.createMessage {
                    addFile(filename, channelProvider)
                    embed {
                        title = "${user.globalName ?: user.username}'s mashup"
                        color = Color(Random.nextInt(0xFFFFFF))
                        image = "attachment://$filename"
                        footer { text = "© 2026 mash-it" }
                    }
                }
            }

            // Best quality first. PNGs have no GIF resolution, so only one attempt.
            val resolutions = if (downloadType == DownloadType.PNG) {
                listOf(ImageRes.NORMAL)
            } else {
                listOf(ImageRes.NORMAL, ImageRes.SMALL, ImageRes.XS)
            }

            var message: Message? = null

            for ((index, res) in resolutions.withIndex()) {
                val isLast = index == resolutions.lastIndex

                // Reuse the pre-generated data for the first attempt, generate the rest on demand
                val payload = (if (index == 0) data else null)
                    ?: imageService.requestCompositeData(
                        wallet = wallet,
                        downloadType = downloadType,
                        imageRes = res
                    )
                    ?: throw IllegalStateException("Failed to generate $res composite image data")

                val (bytes, size) = payload

                // Too big -> next resolution (unless it's the last one)
                if (size > MAX_UPLOAD_BYTES && !isLast) continue

                try {
                    message = post(bytes, size)
                    break
                } catch (e: KtorRequestException) {
                    // Safety net: Discord still said 413
                    if (e.status.code != 413 || isLast) throw e
                }
            }

            val sent = message
                ?: throw IllegalStateException("Could not produce an uploadable image")

            CoroutineScope(Dispatchers.IO).launch {
                runCatching {
                    sent.addReaction(ReactionEmoji.Unicode("🔥"))
                }
            }

        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            println("sendMashup failed for $wallet: ${e::class.simpleName}: ${e.message}")
            reportToTestChannel("Mashup: ${e::class.simpleName}: ${e.message} for wallet $wallet")
        }
    }
}