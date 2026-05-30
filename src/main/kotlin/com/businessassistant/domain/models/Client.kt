package com.businessassistant.domain.models

import kotlinx.serialization.Serializable

@Serializable
data class Client(
    val id: Int,
    val userId: Int,
    val name: String,
    val email: String? = null,
    val phone: String? = null,
    val company: String? = null,
    val notes: String? = null,
    val createdAt: String,
    val updatedAt: String
)
