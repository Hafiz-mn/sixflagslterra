package com.sixflags.kmp.dining.presentation

import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.restaurant.model.Restaurant
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * This class is responsible for maintaining the list of menu items throughout the food ordering
 * flow, allowing ease of access to menu content across screens without requiring screens to pass
 * data from one to another.
 */
internal class RestaurantMenuHandler {
    private val _selectedRestaurant = MutableStateFlow<Restaurant?>(null)
    val selectedRestaurant = _selectedRestaurant.asStateFlow()

    private val _menuItems = MutableStateFlow<List<RichMenuItem>>(emptyList())
    val menuItems = _menuItems.asStateFlow()

    private val _selectedModifiers = MutableStateFlow<List<MenuItemModifier>>(emptyList())
    val selectedModifiers = _selectedModifiers.asStateFlow()

    @Suppress("ktlint:standard:backing-property-naming")
    private val _deselectedIngredientIds = MutableStateFlow<List<String>>(emptyList())
    val deselectedItemIngredients = _deselectedIngredientIds.asStateFlow()

    suspend fun postSelectedRestaurant(restaurant: Restaurant) {
        _selectedRestaurant.emit(restaurant)
    }

    suspend fun postMenuItems(items: List<RichMenuItem>) {
        _menuItems.emit(items)
    }

    suspend fun postModifiers(modifiers: List<MenuItemModifier>) {
        _selectedModifiers.emit(modifiers)
    }

    suspend fun postDeselectedIngredients(ids: List<String>) {
        _deselectedIngredientIds.emit(ids)
    }
}
