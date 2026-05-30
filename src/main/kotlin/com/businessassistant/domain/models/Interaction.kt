package com.businessassistant.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Interaction(
    val id: Int,
    val clientId: Int,
    val userId: Int,
    val type: String,
    val description: String,
    val aiSummary: String? = null,
    val createdAt: String
)
