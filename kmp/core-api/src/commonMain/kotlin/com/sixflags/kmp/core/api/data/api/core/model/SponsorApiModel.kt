package com.sixflags.kmp.core.api.data.api.core.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SponsorApiModel(
    @SerialName("sponsorId")
    val id: Int,
    @SerialName("sponsorName")
    val name: String?,
    @SerialName("logo")
    val logo: String? = null,
    @SerialName("logoLarge")
    val logoLarge: String? = null,
    @SerialName("logoMedium")
    val logoMedium: String? = null,
    @SerialName("logoSmall")
    val logoSmall: String? = null,
)
