package com.sixflags.kmp.dining.presentation

import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_CONTENT_DININGPASS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_CONTENT_DISCOUNT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_CONTENT_ITEMSUBTOTAL
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_CONTENT_SURCHARGE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_CONTENT_TAX
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_TOTAL_DISCOUNT
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.presentation.model.OrderTotalLineUiModel
import com.sixflags.kmp.dining.presentation.model.OrderTotalLineUiModel.Companion.BENEFITS_CTA
import com.sixflags.kmp.dining.presentation.model.OrderTotalLineUiModel.Companion.ITEM_DISCOUNTS
import com.sixflags.kmp.dining.presentation.model.OrderTotalLineUiModel.Companion.SUBTOTAL_ALL
import com.sixflags.kmp.dining.presentation.model.OrderTotalLineUiModel.Companion.SURCHARGE
import com.sixflags.kmp.dining.presentation.model.OrderTotalLineUiModel.Companion.TAX
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel

internal fun BagTotal.toUiModel(
    stringResolver: StringResolver,
    diningPassMeals: List<String> = emptyList(),
): OrderTotalUiModel {
    return OrderTotalUiModel(
        inProgress = false,
        error = null,
        lines = mapTotalLines(stringResolver, diningPassMeals),
        grandTotalText = CurrencyFormatter.format(totalDue),
    )
}

private fun BagTotal.mapTotalLines(
    stringResolver: StringResolver,
    diningPassMeals: List<String>,
): List<OrderTotalLineUiModel> = buildList {
    add(
        OrderTotalLineUiModel(
            label = stringResolver.resolve(BAG_CONTENT_ITEMSUBTOTAL),
            value = CurrencyFormatter.format(subTotal),
            captions = emptyList(),
            valueUiTag = SUBTOTAL_ALL,
        ),
    )
    add(
        OrderTotalLineUiModel(
            label = stringResolver.resolve(BAG_CONTENT_TAX),
            value = CurrencyFormatter.format(tax),
            captions = emptyList(),
            valueUiTag = TAX,
        ),
    )
    if (discount > 0.0) {
        add(
            OrderTotalLineUiModel(
                label = stringResolver.resolve(BAG_CONTENT_DISCOUNT),
                value = stringResolver.resolve(
                    id = BAG_TOTAL_DISCOUNT,
                    args = arrayOf(CurrencyFormatter.format(discount)),
                ),
                captions = emptyList(),
                valueUiTag = ITEM_DISCOUNTS,
            ),
        )
    }
    if (tenders > 0.0) {
        add(
            OrderTotalLineUiModel(
                label = stringResolver.resolve(BAG_CONTENT_DININGPASS),
                value = stringResolver.resolve(
                    id = BAG_TOTAL_DISCOUNT,
                    args = arrayOf(CurrencyFormatter.format(tenders)),
                ),
                captions = diningPassMeals,
                valueUiTag = BENEFITS_CTA,
            ),
        )
    }
    if (surcharge > 0.0) {
        add(
            OrderTotalLineUiModel(
                label = stringResolver.resolve(BAG_CONTENT_SURCHARGE),
                value = CurrencyFormatter.format(surcharge),
                captions = emptyList(),
                valueUiTag = SURCHARGE,
            ),
        )
    }
}
