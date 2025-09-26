package com.sixflags.kmp.dining.fakes

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.BraintreeTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.VNTokenApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.api.data.api.foodordering.model.ArrivalTimeApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.FoodLocationTimeSlotsApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.OrderStatusApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderItemApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderModifierApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassCreditApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassEligibleItems
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassesApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNFoodLocationApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNLocationOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalsApiModel
import com.sixflags.kmp.core.test.FakeApi

internal class FakeFoodOrderingApi(override var isError: Boolean) : FakeApi, FoodOrderingApi {

    override suspend fun setNotificationsToken(
        notificationToken: String,
        existingVNTokenApiModel: VNTokenApiModel?,
    ): ApiResult<VNTokenApiModel> {
        return apiResult { existingVNTokenApiModel!! }
    }

    override suspend fun getNewOrder(
        parkId: Int,
        restaurantId: Int,
    ): ApiResult<VNLocationOrderApiModel> = apiResult { fakeOrder }

    override suspend fun getOrderTotals(bag: VNOrderApiModel): ApiResult<VNOrderTotalsApiModel> =
        apiResult { fakeOrderTotals }

    override suspend fun getPaymentToken(tokenApiModel: VNAccessTokenApiModel): ApiResult<BraintreeTokenApiModel> {
        return apiResult { BraintreeTokenApiModel("token") }
    }

    override suspend fun getAvailableTimeslots(parkId: Int): ApiResult<List<FoodLocationTimeSlotsApiModel>> {
        return apiResult { fakeTimeslots }
    }

    override suspend fun submitOrder(orderApiModel: VNLocationOrderApiModel): ApiResult<VNCompletedOrderApiModel> {
        return apiResult { fakeCompletedOrder }
    }

    override suspend fun processOrder(orderApiModel: VNLocationOrderApiModel): ApiResult<OrderStatusApiModel> {
        return apiResult { OrderStatusApiModel("OK") }
    }

    override suspend fun getPastOrders(tokenApiModel: VNAccessTokenApiModel): ApiResult<List<VNCompletedOrderApiModel>> {
        return apiResult { listOf(fakeCompletedOrder) }
    }

    override suspend fun getDiningPassCredits(order: VNLocationOrderApiModel): ApiResult<VNDiningPassesApiModel> {
        return apiResult { fakeDiningPass }
    }

    companion object {
        val fakeTimeslots = listOf(
            FoodLocationTimeSlotsApiModel(
                restaurantId = 1,
                arrivalTimes = listOf(
                    ArrivalTimeApiModel(
                        startTime = "2023-04-19T04:45:00",
                        endTime = "2023-04-19T05:00:00",
                        display = "04:45 - 05:00",
                    ),
                ),
            ),
            FoodLocationTimeSlotsApiModel(
                restaurantId = 2,
                arrivalTimes = emptyList(),
            ),
            FoodLocationTimeSlotsApiModel(
                restaurantId = 1277,
                arrivalTimes = listOf(
                    ArrivalTimeApiModel(
                        startTime = "2023-04-19T04:45:00",
                        endTime = "2024-04-19T05:00:00",
                        display = "04:45 - 05:00",
                    ),
                ),
            ),
        )
        val fakeCompletedOrder = VNCompletedOrderApiModel(
            orderId = "9ba8b328-9b1d-43d9-9894-d6017aec3fbe",
            orderNumber = "4842",
            orderDate = "2023-04-18T00:00:00Z",
            orderDisplayStatus = "Queued",
            foodLocation = VNFoodLocationApiModel(restaurantId = 1, parkId = 1),
            items = listOf(
                VNCompletedOrderItemApiModel(
                    id = "item1",
                    quantity = 1,
                    modifiers = listOf(
                        VNCompletedOrderModifierApiModel(
                            id = "extra1",
                            name = "Extra bacon",
                            currentPriceInCents = 150,
                        ),
                    ),
                    name = "Burger with fries",
                    currentPriceInCents = 1599,
                ),
            ),
            orderTotals = VNOrderTotalApiModel(0, 0, 0, 0, 0, 0),
            arrivalTime = ArrivalTimeApiModel(
                startTime = "2023-04-19T04:45:00",
                endTime = "2023-04-19T05:00:00",
                display = "04:45 - 05:00",
            ),
            orderStatus = "processing",
        )
        val fakeAccessToken = VNTokenApiModel(
            accessToken = VNAccessTokenApiModel(
                userId = "1234",
                deviceId = "1234",
                authToken = "1234",
                authTokenSecret = "1234",
                secretId = "1234",
            ),
        )
        val fakeOrder = VNLocationOrderApiModel(
            order = VNOrderApiModel(
                originParkId = 1,
                parkId = 1,
                restaurantId = 1277,
                venueUuid = "1234",
                standMenuUuid = "1234",
                standUuid = "1234",
                orderId = "1234",
                folioIds = emptyList(),
                accessToken = fakeAccessToken.accessToken,
                affiliations = emptyList(),
                discounts = emptyList(),
                timeSlot = null,
                tenders = emptyList(),
                items = emptyList(),
                paymentNonce = null,
                paymentType = null,
                discountFolioId = null,
            ),
        )
        val fakeOrderTotals = VNOrderTotalsApiModel(
            total = VNOrderTotalApiModel(
                subTotal = 999,
                discount = 0,
                taxes = 100,
                totalDue = 1099,
                tenders = 0,
            ),
            order = fakeOrder.order,
        )

        val fakeDiningPass = VNDiningPassesApiModel(
            diningPasses = listOf(
                VNDiningPassApiModel(
                    folioId = "1234",
                    credits = listOf(
                        VNDiningPassCreditApiModel(
                            creditId = "123",
                            diningPlanType = DiningCategoryApiModel.MEAL,
                            tenderType = "asdp_meal",
                            value = 700,
                            usedOn = null,
                            currentServerTime = "2024-04-25T13:45:22.3",
                            availability = "2024-04-25T13:45:22",
                            delayTime = "",
                            delayTimeLocked = false,
                            isUnlimited = false,
                        ),
                        VNDiningPassCreditApiModel(
                            creditId = "123",
                            diningPlanType = DiningCategoryApiModel.SNACK,
                            tenderType = "asdp_snack",
                            value = 400,
                            usedOn = null,
                            currentServerTime = "2024-04-25T13:45:22.3",
                            availability = "2024-04-25T13:45:22",
                            delayTime = "",
                            delayTimeLocked = false,
                            isUnlimited = false,
                        ),
                        VNDiningPassCreditApiModel(
                            creditId = "123",
                            diningPlanType = DiningCategoryApiModel.SNACK,
                            tenderType = "asdp_lunch",
                            value = 400,
                            usedOn = null,
                            currentServerTime = "2024-04-25T13:45:22.3",
                            availability = "2024-04-25T13:45:22",
                            delayTime = "",
                            delayTimeLocked = false,
                            isUnlimited = false,
                        ),
                    ),
                    folioName = "Jack",
                    passType = "Dining",
                ),
            ),
            eligibleItems = listOf(
                VNDiningPassEligibleItems(
                    quantity = 1,
                    name = "burger1",
                    currentPriceInCents = 10,
                    uuid = "UUIDBurger",
                    diningPlanType = DiningCategoryApiModel.MEAL.diningCategoryName,
                ),
            ),
        )
    }
}
