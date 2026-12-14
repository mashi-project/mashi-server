package com.mashiverse.utils.helpers.image

import com.mashiverse.data.models.img.ImageArgs
import com.mashiverse.utils.config.constants.DEFAULT_IMG_HEIGHT
import com.mashiverse.utils.config.constants.DEFAULT_IMG_WIDTH
import com.mashiverse.utils.config.constants.DEFAULT_TRAIT_HEIGHT
import com.mashiverse.utils.config.constants.DEFAULT_TRAIT_WIDTH

fun getScaledArgs(factor: Float): ImageArgs {
    return ImageArgs(
        width = (DEFAULT_IMG_WIDTH * factor).toInt(),
        height = (DEFAULT_IMG_HEIGHT * factor).toInt(),
        traitWidth = (DEFAULT_TRAIT_WIDTH * factor).toInt(),
        traitHeight = (DEFAULT_TRAIT_HEIGHT * factor).toInt()
    )
}

fun ImageArgs.toMap() = mapOf(
    "IMAGE_WIDTH" to this.width,
    "IMAGE_HEIGHT" to this.height,
    "TRAIT_WIDTH" to this.traitWidth,
    "TRAIT_HEIGHT" to this.traitHeight,
)

fun getAssetOrder() = listOf(
    "background",
    "hair_back",
    "cape",
    "bottom",
    "upper",
    "head",
    "eyes",
    "hair_front",
    "hat",
    "left_accessory",
    "right_accessory"
)