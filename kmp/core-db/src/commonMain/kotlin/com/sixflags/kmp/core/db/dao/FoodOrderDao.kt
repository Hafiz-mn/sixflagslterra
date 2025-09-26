package com.sixflags.kmp.core.db.dao

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderApiModel
import com.sixflags.kmp.core.db.FoodOrderDbModel
import com.sixflags.kmp.core.db.FoodOrderItemDbModel
import com.sixflags.kmp.core.db.SixFlagsDb
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.core.utils.parseDateTime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class FoodOrderDao(
    private val dbRef: SixFlagsDb,
    private val dispatcherProvider: DispatcherProvider,
) {
    private val orderQueries = dbRef.foodOrderDbModelQueries
    private val orderItemQueries = dbRef.foodOrderItemDbModelQueries

    fun observeOrders(parkId: Int): Flow<List<Pair<FoodOrderDbModel, List<FoodOrderItemDbModel>>>> {
        return orderQueries.getAllOrdersByPark(parkId = parkId.toLong()).asFlow()
            .mapToList(dispatcherProvider.io())
            .map { orderList ->
                orderList.map { order ->
                    val orderItems = orderItemQueries.getItemsForOrder(orderId = order.id)
                        .executeAsList()
                    order to orderItems
                }
            }.flowOn(dispatcherProvider.io())
    }

    fun addOrder(orderData: Pair<FoodOrderDbModel, List<FoodOrderItemDbModel>>) {
        // We are storing the order and its items in two different tables, and as SQLDelight
        // doesn't offer relationship based queries, we need to interact with both tables
        // manually.
        //
        // Therefore we need to iterate over the line items, place them in their respective table
        // along with the related order ID, and also save the order object itself
        val order = orderData.first
        val items = orderData.second
        dbRef.transaction {
            insertOrder(order)
            items.forEach { orderItem ->
                insertOrderItem(orderItem)
            }
        }
    }

    fun updateOrders(orders: List<VNCompletedOrderApiModel>) {
        // Get all existing orders and associate them by their order ID
        val existingOrders = orderQueries.getOrdersByIds(orders.map { it.orderId }).executeAsList()
            .associateBy { it.id }

        // Initiate a transaction so we can execute all of the DB updates in a single DB transaction
        dbRef.transaction {
            // Map the orders to DB Models and insert/update them into the DB
            orders.mapNotNull { apiModel ->
                val existingOrder = existingOrders[apiModel.orderId]
                apiModel.toDbModel(
                    existingId = existingOrder?.id,
                    existingArrivalTime = existingOrder?.arrivalTime,
                    parkId = existingOrder?.parkId ?: 0L,
                    restaurantId = existingOrder?.restaurantId ?: 0L,
                    restaurantName = existingOrder?.restaurantName ?: "",
                    restaurantImage = existingOrder?.restaurantImage,
                )
            }.forEach { (updatedOrder, _) ->
                // We don't need to update the order items, as the are now going to have changed.
                insertOrder(updatedOrder)
            }
        }
    }

    suspend fun getOrderById(id: String): FoodOrderDbModel? {
        return withContext(dispatcherProvider.io()) {
            orderQueries.getOrderById(id)
                .executeAsOneOrNull()
        }
    }

    fun observeOrderById(id: String): Flow<FoodOrderDbModel?> {
        return orderQueries.getOrderById(id)
            .asFlow()
            .mapToOneOrNull(dispatcherProvider.io())
            .flowOn(dispatcherProvider.io())
    }

    fun getOrderItems(orderId: String): List<FoodOrderItemDbModel> {
        return orderItemQueries.getItemsForOrder(orderId).executeAsList()
    }

    private fun insertOrder(order: FoodOrderDbModel) {
        orderQueries.insertUpdateOrder(
            id = order.id,
            orderNumber = order.orderNumber,
            orderTimestamp = order.orderTimestamp,
            parkId = order.parkId,
            restaurantId = order.restaurantId,
            restaurantName = order.restaurantName,
            restaurantImage = order.restaurantImage,
            arrivalTime = order.arrivalTime,
            subTotal = order.subTotal,
            discount = order.discount,
            taxes = order.taxes,
            total = order.total,
            status = order.status,
            statusText = order.statusText,
        )
    }

    private fun insertOrderItem(orderItem: FoodOrderItemDbModel) {
        orderItemQueries.insertUpdateOrderItem(
            id = orderItem.id,
            itemId = orderItem.itemId,
            orderId = orderItem.orderId,
            name = orderItem.name,
            modifiers = orderItem.modifiers,
            linePrice = orderItem.linePrice,
            quantity = orderItem.quantity,
        )
    }
}

fun VNCompletedOrderApiModel.toDbModel(
    existingId: String? = null,
    existingArrivalTime: String? = null,
    parkId: Long,
    restaurantId: Long,
    restaurantName: String,
    restaurantImage: String?,
): Pair<FoodOrderDbModel, List<FoodOrderItemDbModel>>? {
    val items = items.map { orderItem ->
        FoodOrderItemDbModel(
            id = existingId ?: UUID.randomUUIDAsString(),
            itemId = orderItem.id.orEmpty(),
            orderId = orderId,
            name = orderItem.name,
            modifiers = orderItem.modifiers.map { it.name },
            linePrice = orderItem.currentPriceInCents.toLong(),
            quantity = orderItem.quantity.toLong(),
        )
    }
    return orderNumber?.let {
        FoodOrderDbModel(
            id = orderId,
            orderNumber = it,
            orderTimestamp = orderDate.removeSuffix("Z").parseDateTime().unixMillisLong,
            parkId = parkId,
            restaurantId = restaurantId,
            restaurantName = restaurantName,
            restaurantImage = restaurantImage,
            arrivalTime = existingArrivalTime ?: arrivalTime?.display.orEmpty(),
            subTotal = orderTotals.subTotal,
            discount = orderTotals.discount,
            taxes = orderTotals.taxes,
            total = orderTotals.totalDue,
            status = orderStatus,
            statusText = orderDisplayStatus,
        ) to items
    }
}
