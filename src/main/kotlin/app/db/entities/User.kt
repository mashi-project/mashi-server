package com.mashiverse.app.db.entities

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: Long,
    val wallet: String
)
