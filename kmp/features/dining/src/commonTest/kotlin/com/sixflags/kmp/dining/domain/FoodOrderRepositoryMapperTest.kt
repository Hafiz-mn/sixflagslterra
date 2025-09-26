package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.db.FoodOrderDbModel
import com.sixflags.kmp.core.db.FoodOrderItemDbModel
import com.sixflags.kmp.core.test.BaseTest
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_CANCELLED
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_COMPLETE
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_PROCESSING
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_QUEUED
import com.sixflags.kmp.dining.data.FoodOrderingConstants.STATUS_READY
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.CANCELLED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.COMPLETED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.PROCESSING
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.QUEUED
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.READY
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.UNKNOWN
import io.kotest.inspectors.shouldForOne
import io.kotest.matchers.shouldBe
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlin.test.Test

@OptIn(ExperimentalCoroutinesApi::class)
internal class FoodOrderRepositoryMapperTest : BaseTest<FoodOrderRepositoryMapper>() {

    override lateinit var underTest: FoodOrderRepositoryMapper

    @Test
    fun `when mapping orders status is correctly reflected`() = startTest {
        val fakeData: List<Pair<FoodOrderDbModel, List<FoodOrderItemDbModel>>> = listOf(
            Pair(fakeDbModel, listOf(fakeItem)),
            Pair(fakeDbModel.copy(status = STATUS_PROCESSING), emptyList()),
            Pair(fakeDbModel.copy(status = STATUS_READY), emptyList()),
            Pair(fakeDbModel.copy(status = STATUS_COMPLETE), emptyList()),
            Pair(fakeDbModel.copy(status = STATUS_CANCELLED), emptyList()),
            Pair(fakeDbModel.copy(status = "unknown status"), emptyList()),
        )
        createMapper()

        val result = underTest.mapFoodOrders(fakeData)
        result.shouldForOne { foodOrder -> foodOrder.status shouldBe PROCESSING }
        result.shouldForOne { foodOrder -> foodOrder.status shouldBe READY }
        result.shouldForOne { foodOrder -> foodOrder.status shouldBe QUEUED }
        result.shouldForOne { foodOrder -> foodOrder.status shouldBe CANCELLED }
        result.shouldForOne { foodOrder -> foodOrder.status shouldBe COMPLETED }
        result.shouldForOne { foodOrder -> foodOrder.status shouldBe UNKNOWN }
    }

    private fun createMapper() {
        underTest = FoodOrderRepositoryMapper()
    }
}

private val fakeDbModel = FoodOrderDbModel(
    id = "123",
    orderNumber = "order1",
    orderTimestamp = 12345678,
    parkId = 1,
    restaurantId = 1,
    arrivalTime = "",
    subTotal = 1L,
    discount = 1L,
    taxes = 1L,
    total = 1L,
    statusText = "",
    status = STATUS_QUEUED,
    restaurantImage = "",
    restaurantName = "",
)

private val fakeItem = FoodOrderItemDbModel(
    id = "123",
    itemId = "123",
    orderId = "123",
    name = "Burger",
    modifiers = emptyList(),
    linePrice = 1000,
    quantity = 1,
)
