@file:Suppress("ktlint:standard:filename")

package com.sixflags.kmp.home.presentation.selectpark.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

@ImmutableModel
sealed class SelectParkItem {
    @ImmutableModel
    data class StateHeader(
        val stateText: String,
    ) : SelectParkItem()

    @ImmutableModel
    data class SelectParkUiModel(
        val parkId: Int,
        val name: String,
        val distanceText: String?,
        val locationText: String,
        val parkImageUrl: String?,
        val isWaterPark: Boolean,
        val latitude: Double,
        val longitude: Double,
    ) : SelectParkItem()
}
