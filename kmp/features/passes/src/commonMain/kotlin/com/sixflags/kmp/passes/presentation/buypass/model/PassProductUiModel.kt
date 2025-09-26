package com.sixflags.kmp.passes.presentation.buypass.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.passes.presentation.buypass.detail.GROUP_PASS_ID

/**
 * @param priceCaptionTexts     A list of [PassCaptionText] that are displayed in the top right corner
 *                              of the pass card. Will each include the text style.
 * @param prePriceCaption       The text, if any, to be displayed above the [priceText] at the bottom
 *                              of the card
 * @param priceText             The large text with the price of the pass
 * @param includeMonthSuffix    If true, append `/month` to the end of the [priceText].
 * @param postPriceCaption      The text, if any, to be displayed below the [priceText]
 * @param showSaveMoreCTA If true, CTA to buy a group pass should be shown
 */
@ImmutableModel
data class PassProductUiModel(
    val id: String,
    val parkId: Int,
    val accessoId: String,
    val title: String,
    val priceCaptionTexts: List<PassCaptionText>,
    val description: String,
    val prePriceCaption: String?,
    val priceText: String,
    val includeMonthSuffix: Boolean,
    val postPriceCaption: String?,
    val passColor: PassColorUiModel,
    val benefits: List<ProductBenefitUiModel>,
    @Deprecated("No longer needed due to design updates; to be removed at a future date.")
    val showSaveMoreCTA: Boolean = false,
    val purchaseUrl: String,
    val isAllParksPassport: Boolean = false,
    val footerText: String?,
) {
    fun isGroupPass() = id == GROUP_PASS_ID
}
