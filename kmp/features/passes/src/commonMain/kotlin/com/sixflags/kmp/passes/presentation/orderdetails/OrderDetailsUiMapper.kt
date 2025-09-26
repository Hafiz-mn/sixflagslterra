package com.sixflags.kmp.passes.presentation.orderdetails

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderItemUiModel

internal class OrderDetailsUiMapper {

    fun mapOrderItem(
        item: Folio,
        validParkName: String,
        isAlreadyAdded: Boolean,
    ): OrderItemUiModel {
        return OrderItemUiModel(
            folioId = item.id,
            name = item.name,
            homeParkId = item.homeParkId,
            parkName = validParkName,
            isAlreadyAdded = isAlreadyAdded,
        )
    }
}
