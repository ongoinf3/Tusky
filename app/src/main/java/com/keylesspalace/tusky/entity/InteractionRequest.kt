package com.keylesspalace.tusky.entity

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import java.util.Date

@JsonClass(generateAdapter = true)
data class InteractionRequest(
    val id: String,
    val type: String,
    @Json(name = "created_at") val createdAt: Date? = null,
    val account: Account,
    val status: Status,
    @Json(name = "accepted_at") val acceptedAt: Date? = null,
    @Json(name = "rejected_at") val rejectedAt: Date? = null,
    val uri: String? = null
)
