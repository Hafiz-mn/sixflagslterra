package com.sixflags.kmp.core.db.dao.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class VNTokenDbModel internal constructor(
    @SerialName("userId")
    val userId: String,
    @SerialName("deviceId")
    val deviceId: String,
    @SerialName("authToken")
    val authToken: String,
    @SerialName("authTokenSecret")
    val authTokenSecret: String,
    @SerialName("secretId")
    val secretId: String,
)
