package com.sixflags.kmp.passes.data.api.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal data class LicensePlatesValidationApiModel(
    @SerialName("isEditable")
    val isEditable: Boolean,
    @SerialName("validationMessage")
    val validationMessage: String,
)
