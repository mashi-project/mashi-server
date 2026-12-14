package com.mashiverse.server.routes.models

import kotlinx.serialization.Serializable

@Serializable
data class HistoryPageResponse(
    val items: List<HistoryItemResponse>,
    val hasNextPage: Boolean
)