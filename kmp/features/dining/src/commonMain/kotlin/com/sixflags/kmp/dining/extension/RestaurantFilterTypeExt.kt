package com.sixflags.kmp.dining.extension

import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import com.sixflags.kmp.dining.presentation.restaurants.model.RestaurantOptionFilter

fun RestaurantOptionFilter.toRestaurantType(): RestaurantFilterType {
    return when (this) {
        RestaurantOptionFilter.DINING_PASS -> RestaurantFilterType.DINING_PASS
        RestaurantOptionFilter.MOBILE_FOOD_ORDERING -> RestaurantFilterType.MOBILE_FOOD_ORDERING
    }
}

fun RestaurantFilterType.toRestaurantOptionType(): RestaurantOptionFilter {
    return when (this) {
        RestaurantFilterType.DINING_PASS -> RestaurantOptionFilter.DINING_PASS
        RestaurantFilterType.MOBILE_FOOD_ORDERING -> RestaurantOptionFilter.MOBILE_FOOD_ORDERING
    }
}
