package com.sixflags.kmp.dining.presentation.menu

import com.sixflags.kmp.core.api.data.api.core.ifNotEmpty
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuCategory
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.SimpleMenuItem
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_CONTENT_CALORIECOUNT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.RESTAURANTMENU_CONTENT_PRICE
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.dining.extension.labelText
import com.sixflags.kmp.dining.presentation.menu.model.CategoryFilterUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.HeaderUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel.RichItemUiModel
import com.sixflags.kmp.dining.presentation.menu.model.MenuUiModel.MenuItemUiModel.SimpleItemUiModel

internal class RestaurantMenuUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapMenu(categories: List<RestaurantMenuCategory>): List<MenuUiModel> = buildList {
        categories.forEach { category ->
            // Add a ui model for each category
            add(HeaderUiModel(categoryId = category.id, title = category.name))
            // Add a ui model for each menu item
            addAll(
                mapMenuItems(category.menuItems),
            )
        }
    }

    fun mapCategories(
        categories: List<RestaurantMenuCategory>,
        selectedCategoryId: String? = null,
    ): List<CategoryFilterUiModel> {
        return categories.map { category ->
            CategoryFilterUiModel(
                categoryId = category.id,
                title = category.name,
                isSelected = selectedCategoryId == category.id,
            )
        }
    }

    fun mapMenuItems(
        menuItems: List<RestaurantMenuItem>,
    ): List<MenuUiModel> = menuItems.map(::mapMenuItem)

    fun mapSearchResultText(itemCount: Int, searchQuery: String): String {
        return if (itemCount > 0) {
            stringResolver.resolve(
                StringAssetIdentifiers.RESTAURANTMENU_SEARCH_QUANTITYRESULT,
                arrayOf(itemCount.toString(), searchQuery),
            )
        } else {
            stringResolver.resolve(
                StringAssetIdentifiers.RESTAURANTMENU_SEARCH_NORESULT,
                arrayOf(searchQuery),
            )
        }
    }

    private fun mapMenuItem(menuItem: RestaurantMenuItem): MenuItemUiModel {
        return when (menuItem) {
            is RichMenuItem -> {
                RichItemUiModel(
                    id = menuItem.id,
                    thumbnailUrl = menuItem.imageUrl,
                    title = menuItem.name,
                    calorieText = menuItem.calories.ifNotEmpty { calories ->
                        stringResolver.resolve(
                            RESTAURANTMENU_CONTENT_CALORIECOUNT,
                            arrayOf(calories),
                        )
                    },
                    priceText = stringResolver.resolve(
                        RESTAURANTMENU_CONTENT_PRICE,
                        arrayOf(menuItem.baseCost.toString()),
                    ),
                    diningPlanText = menuItem.diningPlanType.labelText(stringResolver),
                )
            }

            is SimpleMenuItem -> SimpleItemUiModel(title = menuItem.name)
        }
    }
}
