package com.sixflags.kmp.dining.fakes

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.restaurant.model.BagTotal
import com.sixflags.kmp.core.domain.restaurant.model.FoodOrderPreview
import com.sixflags.kmp.core.test.FakeRepository
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.dining.domain.FoodOrderRepository
import com.sixflags.kmp.dining.domain.model.FoodOrder
import com.sixflags.kmp.dining.domain.model.FoodOrderItem
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.CANCELLED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.COMPLETED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.PROCESSING
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.QUEUED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.READY
import com.soywiz.klock.DateTime
import kotlinx.coroutines.flow.Flow

internal class FakeFoodOrderRepository(
    override val isError: Boolean,
) : FoodOrderRepository, FakeRepository {

    override fun observeFoodOrders(parkId: Int): Flow<List<FoodOrder>> {
        return flowResult { fakeFoodOrders }
    }

    override suspend fun getFoodOrderPreview(id: String): RepositoryResult<FoodOrderPreview> {
        return repositoryResult { fakeOrderPreview }
    }

    override fun observeOrderById(id: String): Flow<RepositoryResult<FoodOrder>> {
        return flowResult { repositoryResult { fakeFoodOrders.first() } }
    }

    override fun refreshExistingOrders() = Unit

    companion object {

        private val fakeBagTotal = BagTotal(
            subTotal = 13.99,
            discount = 0.0,
            tax = 1.0,
            totalDue = 14.99,
            tenders = 0.0,
            surcharge = 2.0,
        )

        private val fakeFoodOrderItems = listOf(
            FoodOrderItem(
                id = UUID.randomUUIDAsString(),
                name = "Royale with cheese",
                quantity = 1,
                modifiers = listOf(
                    "No pickle",
                    "Coke",
                ),
                itemPrice = 13.99,
            ),
            FoodOrderItem(
                id = UUID.randomUUIDAsString(),
                name = "Royale with cheese",
                quantity = 2,
                modifiers = listOf(
                    "No pickle",
                    "Coke",
                ),
                itemPrice = 13.99,
            ),
        )

        val fakeFoodOrders = listOf(
            FoodOrder(
                orderId = UUID.randomUUIDAsString(),
                orderNumber = "123",
                parkId = 1,
                restaurantId = 1277,
                restaurantName = "All American Cafe",
                restaurantImage = null,
                items = fakeFoodOrderItems,
                total = fakeBagTotal,
                status = QUEUED,
                statusText = "Queued",
                orderDate = DateTime(2023, 2, 18, 16, 0, 0),
            ),
            FoodOrder(
                orderId = UUID.randomUUIDAsString(),
                orderNumber = "234",
                parkId = 1,
                restaurantId = 1277,
                restaurantName = "Johnny Rockets",
                restaurantImage = null,
                items = fakeFoodOrderItems,
                total = fakeBagTotal,
                status = PROCESSING,
                statusText = "Processing",
                orderDate = DateTime(2023, 4, 18, 16, 0, 0),
            ),
            FoodOrder(
                orderId = UUID.randomUUIDAsString(),
                orderNumber = "345",
                parkId = 1,
                restaurantId = 1277,
                restaurantName = "Granny's Grill",
                restaurantImage = "http://www.sixflags.com/image.jpg",
                items = fakeFoodOrderItems,
                total = fakeBagTotal,
                status = READY,
                statusText = "Ready",
                orderDate = DateTime(2023, 1, 18, 16, 0, 0),
            ),
            FoodOrder(
                orderId = UUID.randomUUIDAsString(),
                orderNumber = "456",
                parkId = 1,
                restaurantId = 1277,
                restaurantName = "Dusty Dans",
                restaurantImage = null,
                items = fakeFoodOrderItems,
                total = fakeBagTotal,
                status = COMPLETED,
                statusText = "Completed",
                orderDate = DateTime(2023, 3, 18, 16, 0, 0),
            ),
            FoodOrder(
                orderId = UUID.randomUUIDAsString(),
                orderNumber = "567",
                parkId = 1,
                restaurantId = 1277,
                restaurantName = "Tin Roof Tavern",
                restaurantImage = null,
                items = fakeFoodOrderItems,
                total = fakeBagTotal,
                status = CANCELLED,
                statusText = "Cancelled",
                orderDate = DateTime(2023, 5, 18, 16, 0, 0),
            ),
        )

        val fakeOrderPreview = FoodOrderPreview(
            orderId = "1234-f34if239if23f-32fj2n3f239fn",
            orderNumber = "1234",
            restaurantId = 1277,
            parkId = 1,
            total = fakeBagTotal,
        )
    }
}
