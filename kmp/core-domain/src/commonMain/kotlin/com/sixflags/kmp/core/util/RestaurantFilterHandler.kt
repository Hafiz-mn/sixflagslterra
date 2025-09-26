package com.sixflags.kmp.core.util

import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

interface RestaurantFilterHandler {
    suspend fun selectRestaurantOptionType(optionType: RestaurantFilterType?)

    fun selectedRestaurantOptionType(): StateFlow<RestaurantFilterType?>
}

internal class DefaultRestaurantFilterHandler : RestaurantFilterHandler {
    @Suppress("ktlint:standard:backing-property-naming")
    private val _restaurantOptionTypeFlow = MutableStateFlow<RestaurantFilterType?>(null)

    override suspend fun selectRestaurantOptionType(optionType: RestaurantFilterType?) {
        _restaurantOptionTypeFlow.emit(optionType)
    }

    override fun selectedRestaurantOptionType(): StateFlow<RestaurantFilterType?> {
        return _restaurantOptionTypeFlow.asStateFlow()
    }
}
