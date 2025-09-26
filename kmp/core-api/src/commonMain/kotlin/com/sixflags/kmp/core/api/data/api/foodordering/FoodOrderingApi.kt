package com.sixflags.kmp.core.api.data.api.foodordering

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.BraintreeTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.VNTokenApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.FoodLocationTimeSlotsApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.OrderStatusApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassesApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNLocationOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalsApiModel

interface FoodOrderingApi {

    /**
     * Associates the user's notifications token with their [VNTokenApiModel]. If the user does not
     * currently have a [VNTokenApiModel] then a new one is generated and returned. This ensures
     * that this device is associated with a Venue Next session so we can serve the user with a
     * history of their orders and target push notifications related to that users orders
     * to their device.
     *
     * This is an anonymous workflow in absence of having any user authentication on the device.
     */
    suspend fun setNotificationsToken(
        notificationToken: String,
        existingVNTokenApiModel: VNTokenApiModel?,
    ): ApiResult<VNTokenApiModel>

    suspend fun getNewOrder(
        parkId: Int,
        restaurantId: Int,
    ): ApiResult<VNLocationOrderApiModel>

    suspend fun getOrderTotals(
        bag: VNOrderApiModel,
    ): ApiResult<VNOrderTotalsApiModel>

    suspend fun getPaymentToken(tokenApiModel: VNAccessTokenApiModel): ApiResult<BraintreeTokenApiModel>

    suspend fun getAvailableTimeslots(parkId: Int): ApiResult<List<FoodLocationTimeSlotsApiModel>>

    /**
     * Invoked once the payment has been successfully made via Braintree SDK in order to resolve
     * and submit the order on the Sixflags API. This communicates with VenueNext to ensure
     * that the order gets sent to the vendor
     */
    suspend fun submitOrder(orderApiModel: VNLocationOrderApiModel): ApiResult<VNCompletedOrderApiModel>

    /**
     * Pushes an order through to `Processing` status
     */
    suspend fun processOrder(orderApiModel: VNLocationOrderApiModel): ApiResult<OrderStatusApiModel>

    suspend fun getPastOrders(tokenApiModel: VNAccessTokenApiModel): ApiResult<List<VNCompletedOrderApiModel>>

    suspend fun getDiningPassCredits(order: VNLocationOrderApiModel): ApiResult<VNDiningPassesApiModel>
}
