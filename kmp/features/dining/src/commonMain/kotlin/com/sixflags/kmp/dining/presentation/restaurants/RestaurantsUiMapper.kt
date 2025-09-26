package com.sixflags.kmp.dining.presentation.restaurants

import com.sixflags.kmp.core.domain.restaurant.model.Cuisine
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTS_FILTER_DININGPASS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTS_FILTER_MOBILEORDERING
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTS_ORDERWIDGET_CAPTION
import com.sixflags.kmp.core.ui.extensions.labelText
import com.sixflags.kmp.core.ui.extensions.toUiModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.domain.model.FoodOrder
import com.sixflags.kmp.dining.domain.model.FoodOrderStatus.READY
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineFilterUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.CuisineUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.PendingFoodOrderUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.DINING_PASS
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter.MOBILE_FOOD_ORDERING
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilterUiModel
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantUiModel

internal class RestaurantsUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapRestaurants(
        restaurants: List<Restaurant>,
        showWayFindingCTA: Boolean,
    ): List<RestaurantUiModel> {
        return restaurants.map {
            mapRestaurant(it, showWayFindingCTA)
        }
    }

    fun mapCuisines(restaurants: List<Restaurant>): List<CuisineFilterUiModel> {
        return restaurants.flatMap { it.cuisines }.distinct().map { cuisine ->
            CuisineFilterUiModel(
                cuisine = mapCuisine(cuisine),
                text = cuisine.labelText(stringResolver),
                isSelected = false,
            )
        }.sortedBy { it.cuisine.name }
    }

    fun mapRestaurantOptionFilters(restaurants: List<Restaurant>, restaurantFilterType: RestaurantFilterType?): List<RestaurantOptionFilterUiModel> {
        val hasFoodOrdering = restaurants.any { it.hasMobileFoodOrdering }
        val hasDiningPass = restaurants.any { it.acceptsDiningPass }
        return buildList {
            if (hasFoodOrdering) {
                add(
                    RestaurantOptionFilterUiModel(
                        type = MOBILE_FOOD_ORDERING,
                        labelText = stringResolver.resolve(RESTAURANTS_FILTER_MOBILEORDERING),
                        isEnabled = restaurantFilterType != null,
                    ),
                )
            }
            if (hasDiningPass) {
                add(
                    RestaurantOptionFilterUiModel(
                        type = DINING_PASS,
                        labelText = stringResolver.resolve(RESTAURANTS_FILTER_DININGPASS),
                        isEnabled = restaurantFilterType != null,
                    ),
                )
            }
        }
    }

    fun mapSelectedCuisine(
        cuisines: List<CuisineFilterUiModel>,
        cuisine: Cuisine,
    ): List<CuisineFilterUiModel> {
        return cuisines.map { model ->
            model.copy(
                isSelected = mapCuisine(cuisine) == model.cuisine && !model.isSelected,
            )
        }
    }

    fun mapFoodOrders(orders: List<FoodOrder>): List<PendingFoodOrderUiModel> {
        return orders.map(::mapFoodOrder).sortedBy { it.orderId }
    }

    private fun mapFoodOrder(order: FoodOrder): PendingFoodOrderUiModel {
        return PendingFoodOrderUiModel(
            orderId = order.orderId,
            titleText = order.statusText,
            captionText = stringResolver.resolve(
                id = RESTAURANTS_ORDERWIDGET_CAPTION,
                args = arrayOf(order.restaurantName, order.orderNumber),
            ),
            inProgress = order.status != READY,
        )
    }

    private fun mapRestaurant(
        restaurant: Restaurant,
        showWayFindingCTA: Boolean,
    ): RestaurantUiModel {
        return RestaurantUiModel(
            restaurantId = restaurant.id,
            cuisines = restaurant.cuisines.map { mapCuisine(it) },
            name = restaurant.name,
            description = restaurant.description.orEmpty(),
            hasMobileFoodOrdering = restaurant.hasMobileFoodOrdering,
            acceptsDiningPass = restaurant.acceptsDiningPass,
            isOpen = true,
            imageUrl = restaurant.imageUrl,
            cuisineLabelText = restaurant.cuisines.take(2).joinToString { it.labelText(stringResolver) },
            showWayFindingCTA = showWayFindingCTA,
            location = LocationUiModel(
                latitude = restaurant.location.latitude,
                longitude = restaurant.location.longitude,
            ),
            sponsor = restaurant.sponsor?.toUiModel(stringResolver = stringResolver),
        )
    }

    private fun mapCuisine(cuisine: Cuisine): CuisineUiModel {
        return when (cuisine) {
            Cuisine.AMERICAN -> CuisineUiModel.AMERICAN
            Cuisine.MEXICAN -> CuisineUiModel.MEXICAN
            Cuisine.ITALIAN -> CuisineUiModel.ITALIAN
            Cuisine.HEALTHY -> CuisineUiModel.HEALTHY
            Cuisine.SWEETS -> CuisineUiModel.SWEETS
            Cuisine.SNACKS -> CuisineUiModel.SNACKS
            Cuisine.BAR -> CuisineUiModel.BAR
            Cuisine.ASIAN -> CuisineUiModel.ASIAN
            Cuisine.CLASSIC -> CuisineUiModel.CLASSIC
            Cuisine.CAFE -> CuisineUiModel.CAFE
            Cuisine.SEAFOOD -> CuisineUiModel.SEAFOOD
            Cuisine.UNKNOWN -> CuisineUiModel.UNKNOWN
        }
    }

    fun mapCuisineUiModel(cuisine: CuisineUiModel): Cuisine {
        return when (cuisine) {
            CuisineUiModel.AMERICAN -> Cuisine.AMERICAN
            CuisineUiModel.MEXICAN -> Cuisine.MEXICAN
            CuisineUiModel.ITALIAN -> Cuisine.ITALIAN
            CuisineUiModel.HEALTHY -> Cuisine.HEALTHY
            CuisineUiModel.SWEETS -> Cuisine.SWEETS
            CuisineUiModel.SNACKS -> Cuisine.SNACKS
            CuisineUiModel.BAR -> Cuisine.BAR
            CuisineUiModel.ASIAN -> Cuisine.ASIAN
            CuisineUiModel.CLASSIC -> Cuisine.CLASSIC
            CuisineUiModel.CAFE -> Cuisine.CAFE
            CuisineUiModel.SEAFOOD -> Cuisine.SEAFOOD
            CuisineUiModel.UNKNOWN -> Cuisine.UNKNOWN
        }
    }
}
