package com.mashiverse.data.models.img

import com.mashiverse.utils.helpers.image.getScaledArgs

enum class ImageRes(val args: ImageArgs) {
    NORMAL(getScaledArgs(1.5F)),
    MEDIUM(getScaledArgs(1.0F)),
    SMALL(getScaledArgs(0.75F))
}