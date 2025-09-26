package com.sixflags.kmp.dining.presentation.orders.detail

import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERDETAIL_CONTENT_ITEM
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.domain.model.FoodOrderItem
import com.sixflags.kmp.dining.presentation.orders.detail.model.FoodOrderItemUiModel

internal class FoodOrderDetailUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapOrderItems(items: List<FoodOrderItem>): List<FoodOrderItemUiModel> {
        return items.map(::mapOrderItem)
    }

    private fun mapOrderItem(item: FoodOrderItem): FoodOrderItemUiModel {
        val title = if (item.quantity == 1) {
            item.name
        } else {
            stringResolver.resolve(
                FOODORDERDETAIL_CONTENT_ITEM,
                arrayOf(item.quantity.toString(), item.name),
            )
        }
        return FoodOrderItemUiModel(
            title = title,
            captions = item.modifiers,
            price = CurrencyFormatter.format(item.itemPrice * item.quantity.toDouble()),
        )
    }
}
