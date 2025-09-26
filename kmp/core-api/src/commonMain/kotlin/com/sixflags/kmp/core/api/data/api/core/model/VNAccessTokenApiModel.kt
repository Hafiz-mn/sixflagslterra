package com.sixflags.kmp.core.api.data.api.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNAccessTokenApiModel(
    @SerialName("user_uuid")
    val userId: String,
    @SerialName("device_guid")
    val deviceId: String,
    @SerialName("oauth_token")
    val authToken: String,
    @SerialName("oauth_token_secret")
    val authTokenSecret: String,
    @SerialName("external_secret_id")
    val secretId: String,
)
