package com.sixflags.kmp.dining.presentation.restaurants.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

/**
 * @param orderId - The UUID of the order to identify the entity
 * @param titleText - The title of the widget
 * @param captionText - Caption text of the widget
 * @param inProgress - True if the order should display a progress indicator.
 */
@ImmutableModel
data class PendingFoodOrderUiModel(
    val orderId: String,
    val titleText: String,
    val captionText: String,
    val inProgress: Boolean,
)
