package com.sixflags.kmp.core.api.data.api.foodordering.model

import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/**
 * @param firebaseToken The FCM token received from the android device (if executed on android)
 * @param apnsToken The APNS token received from the ios device (if executed on ios)
 */
@Serializable
data class NotificationRequestApiModel(
    @SerialName("firebaseToken")
    val firebaseToken: String? = null,
    @SerialName("apnsToken")
    val apnsToken: String? = null,
    @SerialName("accessToken")
    val accessToken: VNAccessTokenApiModel? = null,
)
