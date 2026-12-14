package com.mashiverse.data.models.mappers

import com.mashiverse.data.models.mashup.Asset
import com.mashiverse.data.remote.dto.NotifyDto
import com.mashiverse.utils.helpers.network.formatUrl

fun NotifyDto.getAssets(): List<Asset> =
    with(this.assets) {
        listOf(
            "eyes" to this.eyes,
            "head" to this.head,
            "upper" to this.upper,
            "bottom" to this.bottom,
            "cape" to this.cape,
            "hair_back" to this.hairBack,
            "hair_front" to this.hairFront,
            "hat" to this.hat,
            "left_accessory" to this.leftAccessory,
            "right_accessory" to this.rightAccessory,
            "background" to this.background
        ).mapNotNull { (key, value) ->
            if (!value.isNullOrBlank()) Asset(key, value) else null
        }
    }

fun NotifyDto.getAssetLinks(): List<String> =
    listOf(
        "eyes" to assets.eyes,
        "head" to assets.head,
        "upper" to assets.upper,
        "bottom" to assets.bottom,
        "cape" to assets.cape,
        "hair_back" to assets.hairBack,
        "hair_front" to assets.hairFront,
        "hat" to assets.hat,
        "left_acc" to assets.leftAccessory,
        "right_acc" to assets.rightAccessory,
        "background" to assets.background
    ).mapNotNull { (key, value) ->
        if (!value.isNullOrBlank()) {
            "[$key](${value.formatUrl()})"
        } else null
    }