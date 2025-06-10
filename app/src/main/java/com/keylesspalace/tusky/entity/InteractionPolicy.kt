package com.keylesspalace.tusky.entity

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class InteractionPolicy(
    @Json(name = "can_favourite") val canFavourite: InteractionPolicyRule,
    @Json(name = "can_reply") val canReply: InteractionPolicyRule,
    @Json(name = "can_reblog") val canReblog: InteractionPolicyRule
)

@JsonClass(generateAdapter = true)
data class InteractionPolicyRule(
    @Json(name = "automatic_approval") val automaticApproval: List<String>,
    @Json(name = "manual_approval") val manualApproval: List<String>
)
