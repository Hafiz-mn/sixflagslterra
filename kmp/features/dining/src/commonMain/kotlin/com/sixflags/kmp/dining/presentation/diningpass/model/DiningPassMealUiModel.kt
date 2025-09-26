package com.sixflags.kmp.dining.presentation.diningpass.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

/**
 * @param indexedLineItemId The bag line id with the quantity index appended.
 * @param itemId The menu item id of the item in the bag.
 */
@ImmutableModel
data class DiningPassMealUiModel(
    val indexedLineItemId: String,
    val itemId: String,
    val name: String,
    val priceText: String,
    val hasCreditApplied: Boolean,
    val diningPlanLabel: String,
    val enableApplyCTA: Boolean,
    val creditItemId: String,
)
