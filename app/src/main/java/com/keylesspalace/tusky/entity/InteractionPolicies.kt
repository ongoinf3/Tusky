package com.keylesspalace.tusky.entity

import android.os.Parcelable
import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass
import kotlinx.parcelize.Parcelize

@JsonClass(generateAdapter = true)
data class InteractionPolicies(
    val direct: InteractionPolicy? = null,
    val private: InteractionPolicy? = null,
    val public: InteractionPolicy? = null,
    val unlisted: InteractionPolicy? = null
)

@JsonClass(generateAdapter = true)
@Parcelize
data class InteractionPolicy(
    @Json(name = "can_favourite") val canFavourite: InteractionPolicyRule? = null,
    @Json(name = "can_reply") val canReply: InteractionPolicyRule? = null,
    @Json(name = "can_reblog") val canReblog: InteractionPolicyRule? = null
) : Parcelable

@JsonClass(generateAdapter = true)
@Parcelize
data class InteractionPolicyRule(
    @Json(name = "automatic_approval") val automaticApproval: List<String>? = null,
    @Json(name = "manual_approval") val manualApproval: List<String>? = null
) : Parcelable {
    val userPermission: InteractionPermission
        get() {
            return when {
                automaticApproval?.contains("me") == true -> InteractionPermission.ALLOWED
                manualApproval?.contains("me") == true -> InteractionPermission.REQUIRES_APPROVAL
                else -> InteractionPermission.FORBIDDEN
            }
        }
}

enum class InteractionPermission {
    ALLOWED,
    REQUIRES_APPROVAL,
    FORBIDDEN
}
