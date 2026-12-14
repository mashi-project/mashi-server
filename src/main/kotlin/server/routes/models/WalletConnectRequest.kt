package com.mashiverse.server.routes.models

import kotlinx.serialization.Serializable

@Serializable
data class WalletConnectRequest(
    val address: String,
    val params: Map<String, String> = emptyMap(),
    val message: String? = null,
    val signature: String? = null,
)