package com.sixflags.kmp.core.domain.restaurant

import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenu
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantPreview

interface RestaurantRepository {

    suspend fun getFeaturedRestaurantPreviews(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<RestaurantPreview>>

    suspend fun getSortedRestaurants(parkId: Int): RepositoryResult<List<Restaurant>>

    suspend fun getRestaurantById(
        restaurantId: Int,
    ): RepositoryResult<Restaurant>

    suspend fun getRestaurantMenu(parkId: Int, restaurantId: Int): RepositoryResult<RestaurantMenu>

    fun clearInMemoryRestaurantCache()
}
