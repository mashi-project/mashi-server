package com.mashiverse.data.models.mashup

import kotlinx.serialization.Serializable

@Serializable
data class Colors(
    val base: String,
    val eyes: String,
    val hair: String
)