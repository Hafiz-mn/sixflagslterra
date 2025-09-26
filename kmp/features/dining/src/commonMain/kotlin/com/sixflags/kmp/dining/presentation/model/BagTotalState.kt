package com.sixflags.kmp.dining.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel

/**
 * @param inProgress true if the totals are being calculated on the API.
 * @param error will have a value if the totals calculation has failed
 */
@Deprecated(
    message = "Should be replaced with  [OrderTotalUiModel]",
    replaceWith = ReplaceWith("OrderTotalUiModel", "com.sixflags.kmp.dining.presentation.model"),
)
@ImmutableModel
data class BagTotalState(
    val inProgress: Boolean,
    val error: String?,
    val itemTotal: String,
    val taxTotal: String,
    val discount: String,
    val total: String,
) {
    companion object {
        fun initState() = BagTotalState(
            inProgress = true,
            error = null,
            itemTotal = "",
            taxTotal = "",
            discount = "",
            total = "",
        )
    }
}
