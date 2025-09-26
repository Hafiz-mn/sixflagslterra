package com.sixflags.kmp.dining.presentation.bag.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

/**
 * @param lineId The UUID of the item in the local Bag database
 */
@ImmutableModel
data class BagItemUiModel(
    val itemId: String,
    val lineId: String,
    val title: String,
    val price: String,
    val captions: List<String>,
    val diningPlanText: String?,
    val quantity: Int,
)
