package com.sixflags.kmp.dining.presentation.menuitem

import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.CustomiseFoodCompleted
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.MenuItemUpdated
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.ResetSelection
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.ToggleItem
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemState
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine

@ImmutableModel
class CustomizeItemViewModel internal constructor(
    args: Args,
    private val restaurantMenuHandler: RestaurantMenuHandler,
    private val uiMapper: MenuItemUiMapper,
    private val eventBus: EventBus,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<CustomizeItemState, CustomizeItemAction>() {
    data class Args(
        val itemId: String,
    )

    private lateinit var menuItem: RichMenuItem

    // The list of IDs that should be DE-SELECTED when the screen first loads
    private val initialDeselectedIds = mutableListOf<String>()

    // The updated list of the DE-SELECTED items, as the user toggles items on/off
    private val updatedDeselectedIds = mutableListOf<String>()

    init {
        loadData(args)
    }

    override fun initialState(): CustomizeItemState = CustomizeItemState.initState()

    override fun onViewAction(action: CustomizeItemAction) {
        when (action) {
            is ToggleItem -> onItemToggled(action.id)
            ResetSelection -> onResetSelection()
            else -> saveSelection()
        }
    }

    private fun loadData(args: Args) {
        launchScope {
            combine(
                flow = restaurantMenuHandler.menuItems,
                flow2 = restaurantMenuHandler.deselectedItemIngredients,
            ) { menuItems, deselectedIngredientIds ->
                menuItem = menuItems.first { it.id == args.itemId }
                setupInitialSelection(deselectedIngredientIds.toList())
                onDataSetChange(menuItem, deselectedIngredientIds)
            }.collect()
        }
    }

    private fun setupInitialSelection(deselectedIngredientIds: List<String>) {
        updatedDeselectedIds.clear()
        updatedDeselectedIds.addAll(deselectedIngredientIds)
        initialDeselectedIds.clear()
        initialDeselectedIds.addAll(deselectedIngredientIds)
    }

    private fun onDataSetChange(menuItem: RichMenuItem, deselectedIngredientIds: List<String>) {
        // The mapping function works with selected items, whereas in this case we are interested
        // in deselected items. So we invert the deselectedIngredientIds into selectedIds
        val selectedIds = menuItem.ingredients.filter { it.id !in deselectedIngredientIds }
            .map { it.id }
        val uiModels = uiMapper.mapMultiSelectOptions(
            options = menuItem.ingredients,
            selectedIds = selectedIds,
        )
        updateState { state ->
            state.copy(
                items = uiModels,
            )
        }
    }

    private fun onItemToggled(itemId: String) {
        if (itemId in updatedDeselectedIds) {
            updatedDeselectedIds.remove(itemId)
        } else {
            updatedDeselectedIds.add(itemId)
        }
        onDataSetChange(menuItem, updatedDeselectedIds)
    }

    private fun onResetSelection() {
        val resetList = initialDeselectedIds.toList()
        setupInitialSelection(resetList)
        onDataSetChange(menuItem, resetList)
    }

    private fun saveSelection() {
        launchScope {
            restaurantMenuHandler.postDeselectedIngredients(updatedDeselectedIds)
            eventBus.sendEvent(MenuItemUpdated)
        }
        logCustomiseCompletedEvent()
    }

    private fun logCustomiseCompletedEvent() {
        analyticsHandler.logEvent(
            CustomiseFoodCompleted(
                menuItem = menuItem,
                restaurant = restaurantMenuHandler.selectedRestaurant.value!!,
            ),
        )
    }
}
