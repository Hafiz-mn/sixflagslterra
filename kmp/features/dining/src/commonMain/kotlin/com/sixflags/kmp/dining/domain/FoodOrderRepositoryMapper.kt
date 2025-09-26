package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.db.FoodOrderDbModel
import com.sixflags.kmp.core.db.FoodOrderItemDbModel
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderPreview
import com.sixflags.kmp.core.utils.centsToDollars
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_CANCELLED
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_COMPLETE
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_PROCESSING
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_QUEUED
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_READY
import com.sixflags.kmp.dining.domain.model.FoodOrder
import com.sixflags.kmp.dining.domain.model.FoodOrderItem
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.CANCELLED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.COMPLETED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.PROCESSING
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.QUEUED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.READY
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.UNKNOWN
import com.soywiz.klock.DateTime

internal class FoodOrderRepositoryMapper {

    fun mapFoodOrders(orders: List<Pair<FoodOrderDbModel, List<FoodOrderItemDbModel>>>): List<FoodOrder> {
        return orders.map { (order, items) ->
            mapFoodOrder(order, items)
        }
    }

    fun mapFoodOrder(order: FoodOrderDbModel, items: List<FoodOrderItemDbModel>): FoodOrder {
        return FoodOrder(
            orderId = order.id,
            orderNumber = order.orderNumber,
            parkId = order.parkId.toInt(),
            restaurantId = order.restaurantId.toInt(),
            restaurantName = order.restaurantName,
            restaurantImage = order.restaurantImage,
            items = items.map(::mapFoodOrderItem),
            total = BagTotal(
                subTotal = order.subTotal.centsToDollars(),
                discount = order.discount.centsToDollars(),
                tax = order.taxes.centsToDollars(),
                totalDue = order.total.centsToDollars(),
                tenders = 0.0,
                surcharge = 0.0,
            ),
            status = mapOrderStatus(order.status),
            statusText = order.statusText,
            orderDate = DateTime.fromUnixMillis(order.orderTimestamp),
        )
    }

    fun mapOrderPreview(order: FoodOrderDbModel): FoodOrderPreview {
        return FoodOrderPreview(
            orderId = order.id,
            orderNumber = order.orderNumber,
            parkId = order.parkId.toInt(),
            restaurantId = order.restaurantId.toInt(),
            total = BagTotal(
                subTotal = order.subTotal.centsToDollars(),
                discount = order.discount.centsToDollars(),
                tax = order.taxes.centsToDollars(),
                totalDue = order.total.centsToDollars(),
                tenders = 0.0, // Food Orders do not display tenders as the API does not provide this.
                surcharge = 0.0, // Food Orders do not display surcharge as the API does not provide this.
            ),
        )
    }

    private fun mapFoodOrderItem(item: FoodOrderItemDbModel): FoodOrderItem {
        return FoodOrderItem(
            id = item.id,
            name = item.name,
            quantity = item.quantity.toInt(),
            modifiers = item.modifiers,
            itemPrice = item.linePrice.centsToDollars(),
        )
    }

    private fun mapOrderStatus(status: String): FoodOrderStatus {
        return when (status) {
            STATUS_QUEUED -> QUEUED
            STATUS_PROCESSING -> PROCESSING
            STATUS_READY -> READY
            STATUS_COMPLETE -> COMPLETED
            STATUS_CANCELLED -> CANCELLED
            else -> UNKNOWN
        }
    }
}
