package com.sixflags.kmp.map.data.api.model

import com.sixflags.kmp.map.data.api.ReferenceIdSerializer
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
internal class LocationApiModel(
    @SerialName("id")
    val id: Int,
    @SerialName("catId")
    val categoryId: Int,
    @SerialName("name")
    val name: String,
    @Serializable(with = ReferenceIdSerializer::class)
    @SerialName("reference")
    val referenceId: List<String>,
    @SerialName("lat")
    val latitude: Double,
    @SerialName("lng")
    val longitude: Double,
    @SerialName("icon")
    val icon: String,
)
