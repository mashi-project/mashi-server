package com.mashiverse.data.models.mashup

import kotlinx.serialization.Serializable

@Serializable
data class Asset(
    val name: String,
    val image: String
)