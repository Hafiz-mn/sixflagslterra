package com.sixflags.kmp.core.test.fakes

import com.sixflags.kmp.core.domain.restaurant.model.RestaurantFilterType
import com.sixflags.kmp.core.util.RestaurantFilterHandler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class FakeRestaurantFilterHandler(
    private val stream: MutableStateFlow<RestaurantFilterType?>,
) : RestaurantFilterHandler {
    override suspend fun selectRestaurantOptionType(optionType: RestaurantFilterType?) {
        stream.emit(optionType)
    }

    override fun selectedRestaurantOptionType(): StateFlow<RestaurantFilterType?> = stream.asStateFlow()
}
