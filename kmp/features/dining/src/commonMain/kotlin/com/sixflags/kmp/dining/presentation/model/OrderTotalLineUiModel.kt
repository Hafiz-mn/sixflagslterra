package com.sixflags.kmp.dining.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

/**
 * @param label The label text
 * @param value The value text
 * @param captions The list of caption texts to display below the [label]
 * @param valueUiTag The UI Tag for automated testing
 */
@ImmutableModel
data class OrderTotalLineUiModel(
    val label: String,
    val value: String,
    val captions: List<String>,
    val valueUiTag: String,
) {
    internal companion object {
        const val ITEM_DISCOUNTS = "auto_Discounts"
        const val SUBTOTAL_ALL = "auto_SubTotalAll"
        const val TAX = "auto_Tax"
        const val BENEFITS_CTA = "auto_Benefits"
        const val SURCHARGE = "auto_Surcharge"
    }
}
