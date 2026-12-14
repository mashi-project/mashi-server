package com.mashiverse.discord.modules

import com.mashiverse.data.models.mappers.getAssetLinks
import com.mashiverse.data.remote.dto.NotifyDto
import com.mashiverse.utils.helpers.network.formatUrl
import dev.kord.common.Color
import dev.kord.rest.builder.message.EmbedBuilder

fun getNotifyEmbed(data: NotifyDto, isRelease: Boolean): EmbedBuilder {
    val urlStr = if (isRelease && data.listing != null) {
        "https://mash-it.io/mashers?listing=${data.listing.listingId}"
    } else {
        "https://mash-it.io/mashers"
    }

    val details = if (isRelease && data.listing != null) {
        """
        Artist: ${data.artistName}
        Price: ${data.listing.priceMatic} USDC
        Max Supply: ${data.listing.maxSupply}
        Max Per-Wallet: ${data.listing.maxPerWallet}
        """.trimIndent()
    } else {
        "Artist: ${data.artistName}"
    }

    val assetLinks = data.getAssetLinks()

    return EmbedBuilder().apply {
        title = data.title
        url = urlStr
        color = Color(0x00FF00) // Green
        image = data.assets.composite.formatUrl()

        field {
            name = "Details"
            value = details
            inline = false
        }

        if (assetLinks.isNotEmpty()) {
            val chunks = assetLinks.chunked((assetLinks.size + 1) / 2)
            chunks.forEachIndexed { index, chunk ->
                field {
                    name = if (index == 0) "Assets" else "Assets (cont.)"
                    value = chunk.chunked(3).joinToString("\n") { it.joinToString(" · ") }
                    inline = true
                }
            }
        }

        footer {
            text = "© 2026 mash-it x ${data.artistName}"
        }
    }
}