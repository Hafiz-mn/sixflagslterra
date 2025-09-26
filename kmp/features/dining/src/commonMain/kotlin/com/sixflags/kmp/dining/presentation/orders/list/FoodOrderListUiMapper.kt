package com.sixflags.kmp.dining.presentation.orders.list

import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.FOODORDERLIST_ORDER_CAPTION
import com.sixflags.kmp.core.utils.LocaleProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.domain.model.FoodOrder
import com.sixflags.kmp.dining.presentation.orders.list.model.FoodOrderUiModel

internal class FoodOrderListUiMapper(
    private val stringResolver: StringResolver,
    private val localeProvider: LocaleProvider,
) {

    fun mapFoodOrders(orders: List<FoodOrder>): List<FoodOrderUiModel> {
        return orders.map(::mapFoodOrder)
    }

    private fun mapFoodOrder(order: FoodOrder): FoodOrderUiModel {
        val orderDate = order.orderDate.format(localeProvider.getDisplayNamedMonthDayYearFormat())
        return FoodOrderUiModel(
            id = order.orderId,
            restaurantName = order.restaurantName,
            thumbnailUrl = order.restaurantImage.orEmpty(),
            caption = stringResolver.resolve(
                id = FOODORDERLIST_ORDER_CAPTION,
                args = arrayOf(orderDate, order.orderNumber),
            ),
        )
    }
}
