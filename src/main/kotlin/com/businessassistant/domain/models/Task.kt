package com.businessassistant.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Task(
    val id: Int,
    val userId: Int,
    val title: String,
    val description: String? = null,
    val priority: String,
    val status: String,
    val deadline: String? = null,
    val createdAt: String,
    val updatedAt: String
)
