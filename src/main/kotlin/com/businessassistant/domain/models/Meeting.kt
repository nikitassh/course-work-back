package com.businessassistant.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Meeting(
    val id: Int,
    val userId: Int,
    val clientId: Int? = null,
    val clientName: String? = null,
    val title: String,
    val description: String? = null,
    val startTime: String,
    val endTime: String? = null,
    val createdAt: String
)
