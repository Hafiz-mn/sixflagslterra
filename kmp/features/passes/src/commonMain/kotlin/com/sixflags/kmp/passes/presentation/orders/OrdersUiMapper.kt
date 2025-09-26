package com.sixflags.kmp.passes.presentation.orders

import com.sixflags.kmp.core.domain.pass.model.EComOrder
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_LONG_DATE
import com.sixflags.kmp.passes.presentation.orders.model.OrderUiModel

internal class OrdersUiMapper {

    fun mapOrder(eComOrder: EComOrder): OrderUiModel {
        return OrderUiModel(
            date = eComOrder.date.format(DISPLAY_LONG_DATE),
            number = eComOrder.number,
        )
    }
}
