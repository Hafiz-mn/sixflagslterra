package com.sixflags.kmp.gaming.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PlayerInfoApiModel(
    @SerialName("firstName")
    val firstName: String,
    @SerialName("lastName")
    val lastName: String,
    @SerialName("age")
    val age: Int,
    @SerialName("email")
    val email: String,
    // When fetching a users reservations, the API returns this as phoneNumber. Seeing as we aren't
    // really interested in this property at that stage, I've just left it as a default null property.
    @SerialName("phone")
    val phone: String? = null,
    @SerialName("deviceID")
    val deviceId: String,
    @Deprecated("To be removed once API is updated")
    @SerialName("mediaNumber")
    val mediaNumber: String,
)
