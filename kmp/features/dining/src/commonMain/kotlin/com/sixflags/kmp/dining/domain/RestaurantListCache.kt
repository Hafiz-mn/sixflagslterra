package com.sixflags.kmp.dining.domain

import com.sixflags.kmp.core.domain.cache.InMemoryCache
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant

internal class RestaurantListCache : InMemoryCache<List<Restaurant>> {
    private var cachedRestaurants: List<Restaurant> = emptyList()

    override fun get(): List<Restaurant>? = cachedRestaurants.ifEmpty { null }

    override fun set(item: List<Restaurant>) {
        cachedRestaurants = item
    }

    fun clear() {
        cachedRestaurants = emptyList()
    }
}
