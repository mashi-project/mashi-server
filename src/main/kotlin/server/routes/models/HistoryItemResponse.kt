package com.mashiverse.server.routes.models

import kotlinx.serialization.Serializable

@Serializable
data class HistoryItemResponse(
    val id: String,
    val wallet: String,
    val imageUrl: String,
    val timestamp: String,
    val imageType: String,
)