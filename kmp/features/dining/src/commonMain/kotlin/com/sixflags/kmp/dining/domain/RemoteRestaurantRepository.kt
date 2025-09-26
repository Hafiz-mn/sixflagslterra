package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.api.data.api.core.model.ApiResult.Success
import com.sixflags.kmp.core.api.data.api.core.model.asRepositoryResult
import com.sixflags.kmp.core.api.domain.RepositoryResult
import com.sixflags.kmp.core.api.domain.flatMap
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.restaurant.RestaurantRepository
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenu
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantPreview
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MAP_RESTAURANT_NORESULT
import com.sixflags.kmp.core.utils.DispatcherProvider
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.data.RestaurantApi
import com.sixflags.kmp.dining.data.model.RestaurantApiModel
import com.sixflags.kmp.dining.data.model.RestaurantsApiModel
import com.sixflags.kmp.dining.data.model.menu.MenuApiModel
import kotlinx.coroutines.withContext

internal class RemoteRestaurantRepository(
    private val restaurantApi: RestaurantApi,
    private val dispatcherProvider: DispatcherProvider,
    private val mapper: RestaurantRepositoryMapper,
    private val restaurantListCache: RestaurantListCache,
    private val stringResolver: StringResolver,
) : RestaurantRepository {
    override suspend fun getFeaturedRestaurantPreviews(
        parkId: Int,
        maxLimit: Int,
    ): RepositoryResult<List<RestaurantPreview>> {
        return fetchRestaurants(parkId = parkId)
            .flatMap { apiModel ->
                val hasFeatured = apiModel.restaurants.any { it.isFeatured }
                mapper.mapPreviews(apiModel)
                    // If we have featured restaurants filter them by featured, otherwise take them all
                    .filter { if (hasFeatured) it.isFeatured else true }
                    .take(maxLimit)
            }
    }

    override suspend fun getSortedRestaurants(parkId: Int): RepositoryResult<List<Restaurant>> {
        return getRestaurants(parkId)
            .onSuccess(restaurantListCache::set)
            .flatMap { restaurants -> restaurants.sortedBy { it.name } }
    }

    private suspend fun getRestaurants(parkId: Int): RepositoryResult<List<Restaurant>> {
        return fetchRestaurants(parkId).flatMap(mapper::mapRestaurants)
    }

    override suspend fun getRestaurantById(restaurantId: Int): RepositoryResult<Restaurant> {
        val inMemoryCache = restaurantListCache.get()
        return withContext(dispatcherProvider.io()) {
            if (!inMemoryCache.isNullOrEmpty()) {
                val selectedRestaurant = inMemoryCache.find { it.id == restaurantId }
                if (selectedRestaurant != null) {
                    RepositoryResult.success(selectedRestaurant)
                } else {
                    RepositoryResult.error(
                        RepositoryError.Generic(
                            NoSuchElementException(),
                            stringResolver.resolve(MAP_RESTAURANT_NORESULT),
                        ),
                    )
                }
            } else {
                fetchRestaurantById(restaurantId = restaurantId).flatMap(mapper::mapRestaurant)
            }
        }
    }

    override suspend fun getRestaurantMenu(
        parkId: Int,
        restaurantId: Int,
    ): RepositoryResult<RestaurantMenu> {
        // We need to fetch the restaurants list to ensure we have the most up to date data.
        // A restaurant can enable/disable mobile food ordering at any time and this is not always
        // instantly reflected in the /restaurant/{{restaurantId}} request.
        val restaurantResult =
            getRestaurants(parkId).flatMap { restaurants ->
                restaurants.first { it.id == restaurantId }
            }
        // If the restaurant has mobile food ordering available then we can retrieve the m rich
        // menu content from the /FoodOrdering api. Otherwise the restaurant does not
        // have food ordering available and we should then use the simple menu content from the
        // /Restaurant API.
        return if (restaurantResult.result?.hasMobileFoodOrdering == true) {
            // This is a hacky workaround for a BE issue. In some cases the BE returns a restaurant
            // with hasMobileFoodOrdering == true but the VenueNext API call for that restaurant returns
            // 400 because that restaurant has been disabled. So we check first if that call
            // succeeds, before mapping the data. If that call fails, we get the simple menu and map
            // its content instead.
            val menuApiModel =
                fetchLatestFoodLocationMenu(
                    parkId = parkId,
                    restaurantId = restaurantId,
                )
            if (menuApiModel != null) {
                // Gets the [RepositoryResult] of [getRestaurantId] request and maps this to a
                // Pair<Restaurant, MenuApiModel> if it succeeds, otherwise propagates the error
                restaurantResult.flatMap { restaurant ->
                    mapper.mapRestaurantRichMenu(restaurant, menuApiModel.categories)
                }
            } else {
                fetchRestaurantById(restaurantId).flatMap { restaurantApiModel ->
                    mapper.mapRestaurantSimpleMenu(restaurantApiModel)
                }
            }
        } else {
            fetchRestaurantById(restaurantId).flatMap { restaurantApiModel ->
                mapper.mapRestaurantSimpleMenu(restaurantApiModel)
            }
        }
    }

    private suspend fun fetchRestaurants(parkId: Int): RepositoryResult<RestaurantsApiModel> {
        return withContext(dispatcherProvider.io()) {
            restaurantApi.fetchRestaurants(parkId = parkId).asRepositoryResult()
        }
    }

    private suspend fun fetchRestaurantById(restaurantId: Int): RepositoryResult<RestaurantApiModel> {
        return withContext(dispatcherProvider.io()) {
            restaurantApi.fetchRestaurantById(restaurantId = restaurantId).asRepositoryResult()
        }
    }

    private suspend fun fetchLatestFoodLocationMenu(
        parkId: Int,
        restaurantId: Int,
    ): MenuApiModel? {
        return withContext(dispatcherProvider.io()) {
            when (
                val result =
                    restaurantApi.fetchFoodLocationMenu(
                        parkId = parkId,
                        restaurantId = restaurantId,
                    )
            ) {
                is Success -> result.data
                else -> null
            }
        }
    }

    override fun clearInMemoryRestaurantCache() {
        restaurantListCache.clear()
    }
}
