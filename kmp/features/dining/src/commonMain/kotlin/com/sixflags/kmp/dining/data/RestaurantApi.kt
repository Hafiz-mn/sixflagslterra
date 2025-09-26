package com.sixflags.kmp.dining.data

import com.sixflags.kmp.core.api.data.api.core.Endpoints.FOOD_ORDERING_LOCATION
import com.sixflags.kmp.core.api.data.api.core.Endpoints.parkRestaurantsTuna
import com.sixflags.kmp.core.api.data.api.core.Endpoints.restaurantByIdTuna
import com.sixflags.kmp.core.api.data.api.core.execute
import com.sixflags.kmp.core.api.data.api.core.get
import com.sixflags.kmp.core.api.data.api.core.model.ApiResult
import com.sixflags.kmp.core.api.data.api.core.post
import com.sixflags.kmp.core.api.data.api.foodordering.model.MenuRequestBodyApiModel
import com.sixflags.kmp.dining.data.model.RestaurantApiModel
import com.sixflags.kmp.dining.data.model.RestaurantsApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuApiModel
import io.ktor.client.HttpClient
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

internal interface RestaurantApi {

    suspend fun fetchRestaurants(parkId: Int): ApiResult<RestaurantsApiModel>

    suspend fun fetchRestaurantById(restaurantId: Int): ApiResult<RestaurantApiModel>

    suspend fun fetchFoodLocationMenu(
        parkId: Int,
        restaurantId: Int,
    ): ApiResult<MenuApiModel>
}

internal class DefaultRestaurantApi(
    private val client: HttpClient,
    private val json: Json,
) : RestaurantApi {

    override suspend fun fetchRestaurants(parkId: Int): ApiResult<RestaurantsApiModel> {
        return client.execute {
            get(baseUrl = "https://sixflags.tunagroup.co", endpoint = parkRestaurantsTuna(parkId))
        }
    }

    override suspend fun fetchRestaurantById(restaurantId: Int): ApiResult<RestaurantApiModel> {
        return client.execute {
            get(baseUrl = "https://sixflags.tunagroup.co", endpoint = restaurantByIdTuna(restaurantId))
        }
    }

    override suspend fun fetchFoodLocationMenu(
        parkId: Int,
        restaurantId: Int,
    ): ApiResult<MenuApiModel> {
        val body = MenuRequestBodyApiModel(parkId, restaurantId)
        return client.execute {
            post(
                endpoint = FOOD_ORDERING_LOCATION,
                jsonBody = json.encodeToString(body),
            )
        }
    }
}
