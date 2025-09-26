package com.sixflags.kmp.dining.data

import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_COMPLETE
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_DINING_INFO
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_HERE
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_HISTORY
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_LOCATION
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_NOTIFICATION_TOKEN
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_PAYMENT_TOKEN
import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_TOTAL
import com.sixflags.kmp.core.api.data.api.core.Endpoints.foodOrderingLocations
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.model.BraintreeTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.VNAccessTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.model.VNTokenApiModel
import com.sixflags.kmp.core.api.data.api.core.post
import com.sixflags.kmp.core.api.data.api.foodordering.FoodOrderingApi
import com.sixflags.kmp.core.api.data.api.foodordering.model.FoodLocationTimeSlotsApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.MenuRequestBodyApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.NotificationRequestApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.OrderStatusApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.OrderTotalRequestApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNCompletedOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNDiningPassesApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNLocationOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderApiModel
import com.sixflags.kmp.core.api.data.api.foodordering.model.VNOrderTotalsApiModel
import com.sixflags.kmp.core.utils.Platform.ANDROID
import com.sixflags.kmp.core.utils.Platform.IOS
import com.sixflags.kmp.core.utils.PlatformUtils
import io.ktor.client.HttpClient
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal class DefaultFoodOrderingApi(
    private val httpClient: HttpClient,
    private val json: Json,
) : FoodOrderingApi {

    override suspend fun setNotificationsToken(
        notificationToken: String,
        existingVNTokenApiModel: VNTokenApiModel?,
    ): ApiResult<VNTokenApiModel> {
        val body = when (PlatformUtils.getPlatform()) {
            IOS -> NotificationRequestApiModel(
                apnsToken = notificationToken,
                accessToken = existingVNTokenApiModel?.accessToken,
            )
            ANDROID -> NotificationRequestApiModel(
                firebaseToken = notificationToken,
                accessToken = existingVNTokenApiModel?.accessToken,
            )
        }
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_NOTIFICATION_TOKEN,
                jsonBody = json.encodeToString(body),
            )
        }
    }

    override suspend fun getNewOrder(
        parkId: Int,
        restaurantId: Int,
    ): ApiResult<VNLocationOrderApiModel> {
        val body = MenuRequestBodyApiModel(parkId = parkId, restaurantId = restaurantId)
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_LOCATION,
                jsonBody = json.encodeToString(body),
            )
        }
    }

    override suspend fun getOrderTotals(bag: VNOrderApiModel): ApiResult<VNOrderTotalsApiModel> {
        val body = OrderTotalRequestApiModel(bag)
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_TOTAL,
                jsonBody = json.encodeToString(body),
            )
        }
    }

    override suspend fun getPaymentToken(
        tokenApiModel: VNAccessTokenApiModel,
    ): ApiResult<BraintreeTokenApiModel> {
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_PAYMENT_TOKEN,
                jsonBody = json.encodeToString(VNTokenApiModel(accessToken = tokenApiModel)),
            )
        }
    }

    override suspend fun getAvailableTimeslots(
        parkId: Int,
    ): ApiResult<List<FoodLocationTimeSlotsApiModel>> {
        return httpClient.execute {
            get(endpoint = foodOrderingLocations(parkId))
        }
    }

    override suspend fun submitOrder(
        orderApiModel: VNLocationOrderApiModel,
    ): ApiResult<VNCompletedOrderApiModel> {
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_COMPLETE,
                jsonBody = json.encodeToString(orderApiModel),
            )
        }
    }

    override suspend fun processOrder(
        orderApiModel: VNLocationOrderApiModel,
    ): ApiResult<OrderStatusApiModel> {
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_HERE,
                jsonBody = json.encodeToString(orderApiModel),
            )
        }
    }

    override suspend fun getPastOrders(
        tokenApiModel: VNAccessTokenApiModel,
    ): ApiResult<List<VNCompletedOrderApiModel>> {
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_HISTORY,
                jsonBody = json.encodeToString(tokenApiModel),
            )
        }
    }

    override suspend fun getDiningPassCredits(order: VNLocationOrderApiModel): ApiResult<VNDiningPassesApiModel> {
        return httpClient.execute {
            post(
                endpoint = FOOD_ORDERING_DINING_INFO,
                jsonBody = json.encodeToString(order),
            )
        }
    }
}
