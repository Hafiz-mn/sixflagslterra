package com.sixflags.kmp.dining.presentation.menuitem

import com.sixflags.kmp.core.api.data.api.core.ifNotEmpty
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.model.MODIFIER_ID_DIVIDER
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.model.ModifierType.COMBO
import com.sixflags.kmp.core.domain.model.ModifierType.EXTRA
import com.sixflags.kmp.core.domain.model.ModifierType.FLAVORS
import com.sixflags.kmp.core.domain.model.ModifierType.INGREDIENTS
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.model.MenuItemComboGroup
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItemOption
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.AddItemToBag
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.FoodCustomizeIntent
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.BAG_REMOVEALERT_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_ACTION_ADDTOBAG
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_ACTION_UPDATEBAG
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_ALLERGENS_CONTENT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_ALLERGENS_EMPTY
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_CONTENT_CALORIECOUNT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_TOAST_UPDATED
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.MenuItemUpdated
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.AlertWithAction
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.None
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.LocationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.getFilteredEvents
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.AddToBag
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.DeleteItem
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.IncrementQuantity
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.ToggleOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.MultiSelectOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.SingleSelectOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class MenuItemViewModel internal constructor(
    private val args: Args,
    private val stringResolver: StringResolver,
    private val uiMapper: MenuItemUiMapper,
    private val restaurantMenuHandler: RestaurantMenuHandler,
    private val locationHandler: LocationHandler,
    private val parkRepository: ParkRepository,
    private val bagRepository: BagRepository,
    private val eventBus: EventBus,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<MenuItemState, MenuItemAction>() {
    /**
     * @param itemId    The UUID of the menu item selected
     * @param bagLineId The UUID of the line item in the bag, if this is launched as an edit
     *                  flow of an existing bag item
     */
    data class Args(
        val itemId: String,
        val bagLineId: String?,
    )

    private var hasLoaded: Boolean = false
    private lateinit var selectedMenuItem: RichMenuItem

    init {
        loadData()
        observeEvents()
    }

    override fun initialState(): MenuItemState = MenuItemState.initState()

    override fun onViewAction(action: MenuItemAction) {
        when (action) {
            is ToggleOption -> toggleItemOption(action.itemId)
            IncrementQuantity -> onIncreaseQuantity()
            AddToBag -> addItemToBag()
            DeleteItem -> showConfirmDeleteDialog()
            else -> onDecreaseQuantity()
        }
    }

    private fun observeEvents() {
        launchScope {
            eventBus.getFilteredEvents<MenuItemUpdated>().collect {
                onMenuItemUpdated()
            }
        }
    }

    private fun loadData() {
        launchScope {
            combine(
                flow = parkRepository.observeSelectedPark().filterNotNull(),
                flow2 = restaurantMenuHandler.menuItems,
                flow3 = restaurantMenuHandler.selectedModifiers,
            ) { park, menuItems, menuItemModifiers ->
                val userIsInPark = locationHandler.isCloseToLocation(park.location)
                val modifierIds = menuItemModifiers.map(MenuItemModifier::id)
                onDataLoaded(menuItems, modifierIds, userIsInPark)
            }.collect()
        }
    }

    private suspend fun onDataLoaded(
        menuItems: List<RichMenuItem>,
        selectedExtraIds: List<String>,
        userIsInPark: Boolean,
    ) {
        // On first load we need to post the menu item selected options, such as extras and ingredients.
        if (!hasLoaded) {
            hasLoaded = true
            selectedMenuItem = menuItems.first { it.id == args.itemId }
            if (args.bagLineId != null) {
                // If we have a bagLineId, then we are editing an item in the cart, therefore we
                // want to retrieve the selected extras and set the selected state of these.
                postBagItemOptions(args.bagLineId)
            } else {
                // When the screen is first initialized and we are not editing an existing cart item,
                // we want to ensure the extras and ingredients are set at their default selected state.
                postDefaultItemOptions()
            }
        }
        updateItemState(selectedMenuItem, selectedExtraIds, userIsInPark)
    }

    private suspend fun postBagItemOptions(lineItemId: String) {
        bagRepository.getBag().onSuccess { bag ->
            val bagItem = bag.items.first { it.lineId == lineItemId }
            // From the menu item, retrieve all of the extras/flavors/ingredients/combos that are
            // in the bag items modifierIds and map these to [MenuItemModifier]s
            val extras = selectedMenuItem.extras
                .filter { it.id in bagItem.modifierIds }
                .map {
                    MenuItemModifier(id = it.id, categoryId = EXTRA.name, modifierType = EXTRA)
                }

            val flavors = selectedMenuItem.flavors
                .filter { it.id in bagItem.modifierIds }
                .map {
                    MenuItemModifier(id = it.id, categoryId = FLAVORS.name, modifierType = FLAVORS)
                }

            val deselectedIngredients = selectedMenuItem.ingredients
                .filter { it.id in bagItem.modifierIds }

            val selectedCombos = selectedMenuItem.combos
                .map { combo -> combo.options.filter { option -> option.id in bagItem.modifierIds } }
                .flatten()
                .map {
                    val categoryId = it.id.substringBefore(MODIFIER_ID_DIVIDER)
                    MenuItemModifier(id = it.id, categoryId = categoryId, modifierType = COMBO)
                }

            // Post these modifiers, in order to trigger a state change.
            with(restaurantMenuHandler) {
                postModifiers(extras + flavors + selectedCombos)
                postDeselectedIngredients(deselectedIngredients.map(RestaurantMenuItemOption::id))
            }

            updateState { state -> state.copy(quantity = bagItem.quantity) }
        }
    }

    private suspend fun postDefaultItemOptions() {
        with(restaurantMenuHandler) {
            postModifiers(emptyList())
            postDeselectedIngredients(emptyList())
        }
    }

    private fun updateItemState(
        item: RichMenuItem,
        selectedExtraIds: List<String>,
        userIsInPark: Boolean,
    ) {
        val allergensText = if (item.allergens.isNullOrEmpty()) {
            stringResolver.resolve(MENUDETAIL_ALLERGENS_EMPTY)
        } else {
            stringResolver.resolve(MENUDETAIL_ALLERGENS_CONTENT, arrayOf(item.allergens!!))
        }
        updateState { state ->
            val itemPriceText = item.getCurrentPriceText(state.quantity, selectedExtraIds)
            state.copy(
                inProgress = false,
                heroImageUrl = item.imageUrl,
                calorieCaption = item.calories.ifNotEmpty { calories ->
                    stringResolver.resolve(
                        MENUDETAIL_CONTENT_CALORIECOUNT,
                        arrayOf(calories),
                    )
                },
                description = item.description,
                priceText = CurrencyFormatter.format(item.baseCost),
                itemExtras = uiMapper.mapMenuItemOptions(item, selectedExtraIds),
                allergensText = allergensText,
                bagCtaText = stringResolver.resolve(
                    id = if (args.bagLineId == null) MENUDETAIL_ACTION_ADDTOBAG else MENUDETAIL_ACTION_UPDATEBAG,
                    args = arrayOf(itemPriceText),
                ),
                isBagCtaEnable = item.hasRequiredSelection(selectedExtraIds),
                shouldDisplayCustomizeCta = item.ingredients.isNotEmpty(),
                itemName = item.name,
                shouldShowDeleteIcon = args.bagLineId != null,
                showFooterActions = userIsInPark,
            )
        }
    }

    private fun showConfirmDeleteDialog() {
        updateState { state ->
            state.copy(
                dialogState = MessageWithActions(
                    title = stringResolver.resolve(BAG_REMOVEALERT_TITLE),
                    message = "",
                    primaryAction = ::onConfirmDelete,
                    secondaryAction = ::onCancelDelete,
                ),
            )
        }
    }

    private fun onConfirmDelete() {
        launchScope {
            bagRepository.removeItem(args.bagLineId!!)
            updateState { state ->
                state.copy(
                    dialogState = DialogState.None,
                    shouldNavigateBack = true,
                )
            }
        }
        logItemInBagAnalyticsEvent(isAddItem = false)
    }

    private fun onCancelDelete() {
        updateState { state ->
            state.copy(
                dialogState = DialogState.None,
            )
        }
    }

    /**
     * This is taking a lot of responsibility off of the UI/client in having to determine if a
     * single select or a multi select item has been checked and at what index.
     *
     * We take all of the [currentState.itemExtras], and split these into SingleSelect and MultiSelect
     * lists. We then separately handle the state updates of these items, with the [id] of the
     * toggled item.
     *
     * Single select options are grouped into sections. These can be flavors or combos.
     *
     * Once this has been computed, we update the [state] with the changes after calculating the
     * revised item cost.
     *
     * Finally, we post the changes of the selected extras to the [restaurantMenuHandler] so we
     * can access the selected extras in the following screens.
     */
    private fun toggleItemOption(id: String) {
        val singleSelectGroups = currentState.itemExtras.filterIsInstance<SingleSelectOption>()
            .groupBy { it.categoryId }

        val multiSelectOptions = currentState.itemExtras.filterIsInstance<MultiSelectOption>()

        val isSingleSelect = singleSelectGroups.any { (_, options) ->
            options.any { it.id == id }
        }
        val isMultiSelect = multiSelectOptions.any { it.id == id }

        // First iterate through group of single select options and ensure only 1 is selected from each group
        val updatedSingleSelectMap =
            if (isSingleSelect) singleSelectGroups.mapSingleSelectStates(id) else singleSelectGroups

        // Next iterate through all the multi selected options and check the selected item, and
        // replace that item in the list.
        val updatedMultiSelectOptions =
            if (isMultiSelect) multiSelectOptions.mapMultiSelectStates(id) else multiSelectOptions

        // Finally, update the menu handler with the newly selected item Modifiers, which will trigger
        // a state update to calculate the item price.
        val newSelectedIds = updatedSingleSelectMap.flatMap { it.value }.filter { it.isSelected } +
            updatedMultiSelectOptions.filter { it.isSelected }
        launchScope {
            restaurantMenuHandler.postModifiers(
                modifiers = uiMapper.mapModifiers(newSelectedIds),
            )
        }
    }

    /**
     * Iterates through the groups of [SingleSelectOption]s and toggles the item selected
     * within its group.
     */
    private fun Map<String, List<SingleSelectOption>>.mapSingleSelectStates(
        toggledOptionId: String,
    ): Map<String, List<SingleSelectOption>> {
        val categoryId = toggledOptionId.split(MODIFIER_ID_DIVIDER).first()
        return map { (header, options) ->
            // We need to check what category/group the selected item is in, before proceeding
            // to toggle the selected state of the items in that group.
            val updatedOptions = if (header == categoryId) {
                options.map { option -> option.copy(isSelected = option.id == toggledOptionId) }
            } else {
                options
            }
            header to updatedOptions
        }.toMap()
    }

    /**
     * Iterates through and returns the list setting the item with the id [toggledOptionId] to
     * invert its selected state.
     */
    private fun List<MultiSelectOption>.mapMultiSelectStates(toggledOptionId: String): List<MultiSelectOption> {
        val toggledMultiSelectIndex = indexOfFirst { it.id == toggledOptionId }
        return mapIndexed { index, option ->
            option.copy(
                isSelected = if (index == toggledMultiSelectIndex) !option.isSelected else option.isSelected,
            )
        }
    }

    private fun onIncreaseQuantity() {
        val selectedExtrasIds = restaurantMenuHandler.selectedModifiers.value.map { it.id }
        val selectedIngredientIds = restaurantMenuHandler.deselectedItemIngredients.value
        updateState { state ->
            val updatedQuantity = state.quantity + 1
            val priceText = selectedMenuItem.getCurrentPriceText(
                quantity = updatedQuantity,
                selectedExtraIds = selectedExtrasIds + selectedIngredientIds,
            )
            state.copy(
                bagCtaText = stringResolver.resolve(
                    id = if (args.bagLineId == null) MENUDETAIL_ACTION_ADDTOBAG else MENUDETAIL_ACTION_UPDATEBAG,
                    args = arrayOf(priceText),
                ),
                quantity = state.quantity + 1,
                enableDecrementQtyCta = true,
            )
        }
    }

    private fun onDecreaseQuantity() {
        if (currentState.quantity > 1) {
            val selectedExtrasIds = restaurantMenuHandler.selectedModifiers.value.map { it.id }
            val selectedIngredientIds = restaurantMenuHandler.deselectedItemIngredients.value
            updateState { state ->
                val updatedQuantity = state.quantity - 1
                val priceText = selectedMenuItem.getCurrentPriceText(
                    quantity = updatedQuantity,
                    selectedExtraIds = selectedExtrasIds + selectedIngredientIds,
                )
                state.copy(
                    bagCtaText = stringResolver.resolve(
                        id = if (args.bagLineId == null) MENUDETAIL_ACTION_ADDTOBAG else MENUDETAIL_ACTION_UPDATEBAG,
                        args = arrayOf(priceText),
                    ),
                    quantity = updatedQuantity,
                    enableDecrementQtyCta = updatedQuantity > 1,
                )
            }
            // If we have a bagLineId we are in edit mode (i.e editing an existing item from the bag)
        } else if (currentState.quantity == 1 && args.bagLineId != null) {
            showConfirmDeleteDialog()
        }
    }

    private fun addItemToBag() {
        val itemId = selectedMenuItem.id
        val selectedItemModifiers = restaurantMenuHandler.selectedModifiers.value
        val deselectedIngredientIds = restaurantMenuHandler.deselectedItemIngredients.value
        val itemUnitPrice = selectedMenuItem.getItemPrice(selectedItemModifiers.map { it.id })
        val deselectedIngredientModifiers = selectedMenuItem.ingredients
            .filter { it.id in deselectedIngredientIds }
            .map {
                MenuItemModifier(
                    id = it.id,
                    categoryId = INGREDIENTS.name,
                    modifierType = INGREDIENTS,
                )
            }
        launchScope {
            if (args.bagLineId.isNullOrEmpty()) {
                logItemInBagAnalyticsEvent(isAddItem = true)
                bagRepository.addToBag(
                    itemId = itemId,
                    quantity = currentState.quantity,
                    modifiers = selectedItemModifiers + deselectedIngredientModifiers,
                    unitPrice = itemUnitPrice,
                )
            } else {
                bagRepository.updateItemInBag(
                    lineItemId = args.bagLineId,
                    itemId = itemId,
                    quantity = currentState.quantity,
                    modifiers = selectedItemModifiers + deselectedIngredientModifiers,
                    unitPrice = itemUnitPrice,
                )
            }

            // Once the cart has been updated, inform the UI to navigate back.
            updateState { state ->
                state.copy(shouldNavigateBack = true)
            }
        }
    }

    private fun resetItemSelection() = launchScope {
        restaurantMenuHandler.postModifiers(emptyList())
        restaurantMenuHandler.postDeselectedIngredients(
            selectedMenuItem.ingredients.map { it.id },
        )
    }

    private suspend fun onMenuItemUpdated() {
        updateState { state ->
            state.copy(
                snackState = AlertWithAction(
                    message = stringResolver.resolve(MENUDETAIL_TOAST_UPDATED),
                    action = ::clearSnackState,
                ),
            )
        }
        delay(SnackState.LENGTH_SHORT)
        clearSnackState()
    }

    private fun clearSnackState() {
        updateState { state ->
            state.copy(
                snackState = None,
            )
        }
    }

    override fun onCleared() {
        // When leaving the screen ensure we deselect any of the extras and select all ingredients
        // so that the menu item is set to its default state. This is to ensure we do not persist
        // the selection state of this menu item when the user navigates back.
        resetItemSelection().invokeOnCompletion {
            super.onCleared()
        }
    }

    // region analytics
    fun sendFoodCustomizeIntentAnalyticsEvent() {
        val event = FoodCustomizeIntent(
            menuItem = selectedMenuItem,
            restaurant = restaurantMenuHandler.selectedRestaurant.value!!,
        )
        analyticsHandler.logEvent(event)
    }

    private fun logItemInBagAnalyticsEvent(isAddItem: Boolean) {
        val restaurant = restaurantMenuHandler.selectedRestaurant.value!!
        if (isAddItem) {
            analyticsHandler.logEvent(
                AddItemToBag(
                    menuItem = selectedMenuItem,
                    restaurant = restaurant,
                    quantity = currentState.quantity,
                ),
            )
        } else {
            analyticsHandler.logEvent(
                DiningEvents.RemoveItemFromBag(
                    menuItem = selectedMenuItem,
                    restaurant = restaurant,
                    quantity = currentState.quantity,
                ),
            )
        }
    }
    // endregion
}

private fun RichMenuItem.getCurrentPriceText(
    quantity: Int,
    selectedExtraIds: List<String>,
): String {
    val singleItemPrice = getItemPrice(selectedExtraIds)
    return CurrencyFormatter.format(singleItemPrice * quantity.toDouble())
}

private fun RichMenuItem.getItemPrice(selectedExtrasIds: List<String>): Double {
    val extrasCost = (ingredients + extras + flavors).sumOfSelected(selectedExtrasIds)
    return baseCost + extrasCost
}

private fun List<RestaurantMenuItemOption>.sumOfSelected(selectedIds: List<String>): Double {
    return filter { it.id in selectedIds }.sumOf { it.additionalCost }
}

/**
 * We need to ensure that if we have flavours that at least one is selected and if we have
 * combos that at least 1 from each group of combo is selected.
 */
private fun RichMenuItem.hasRequiredSelection(selectedExtraIds: List<String>): Boolean {
    val hasRequiredFlavor = (flavors.isEmpty() || flavors.any { it.id in selectedExtraIds })
    val hasRequiredCombo =
        (combos.isEmpty() || combos.all { combo -> combo.hasSelection(selectedExtraIds) })
    return hasRequiredFlavor && hasRequiredCombo
}

/**
 * @return true if any of the combos options IDs are present in [selectedIds]
 */
private fun MenuItemComboGroup.hasSelection(selectedIds: List<String>): Boolean {
    return options.any { option -> option.id in selectedIds }
}
