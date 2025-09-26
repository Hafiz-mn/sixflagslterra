package com.sixflags.kmp.dining.presentation.menuitem

import com.sixflags.kmp.core.api.data.api.core.ifNotEmpty
import com.sixflags.kmp.core.domain.model.MenuItemModifier
import com.sixflags.kmp.core.domain.model.ModifierType.COMBO
import com.sixflags.kmp.core.domain.model.ModifierType.EXTRA
import com.sixflags.kmp.core.domain.model.ModifierType.FLAVORS
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItemOption
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_CONTENT_CALORIECOUNT
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_EXTRAS_TITLE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MENUDETAIL_OPTIONS_TITLE
import com.sixflags.kmp.core.ui.utils.CurrencyFormatter
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.UUID
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.Header
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.MultiSelectOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.SingleSelectOption

internal class MenuItemUiMapper(
    private val stringResolver: StringResolver,
) {

    fun mapMenuItemOptions(
        item: RichMenuItem,
        selectedExtraIds: List<String>,
    ): List<MenuItemOptionUiModel> = buildList {
        val extras = item.extras.map { option -> mapMultiSelectOption(option, selectedExtraIds) }
        val flavors = item.flavors.map { option ->
            mapSingleSelectOption(categoryId = FLAVORS.name, option, selectedExtraIds)
        }
        if (extras.isNotEmpty()) {
            add(
                Header(
                    id = UUID.randomUUIDAsString(),
                    title = stringResolver.resolve(MENUDETAIL_EXTRAS_TITLE),
                    showRequiredPill = false,
                ),
            )
            addAll(extras)
        }
        if (flavors.isNotEmpty()) {
            add(
                Header(
                    id = UUID.randomUUIDAsString(),
                    title = stringResolver.resolve(MENUDETAIL_OPTIONS_TITLE),
                    showRequiredPill = true,
                ),
            )
            addAll(flavors)
        }
        item.combos.forEach { combo ->
            add(
                Header(
                    id = UUID.randomUUIDAsString(),
                    title = combo.title,
                    showRequiredPill = true,
                ),
            )
            addAll(
                combo.options.map { option ->
                    mapSingleSelectOption(categoryId = combo.title, option, selectedExtraIds)
                },
            )
        }
    }

    fun mapMultiSelectOptions(
        options: List<RestaurantMenuItemOption>,
        selectedIds: List<String>,
    ): List<MultiSelectOption> {
        return options.map { option ->
            mapMultiSelectOption(option, selectedIds)
        }
    }

    fun mapModifiers(items: List<MenuItemOptionUiModel>): List<MenuItemModifier> {
        val singleSelects = items.filterIsInstance<SingleSelectOption>()
            .filter { it.isSelected }
            .map { option ->
                MenuItemModifier(
                    id = option.id,
                    categoryId = option.categoryId,
                    modifierType = if (option.categoryId == FLAVORS.name) FLAVORS else COMBO,
                )
            }
        val multiSelects = items.filter { it is MultiSelectOption && it.isSelected }.map {
            MenuItemModifier(
                id = it.id,
                categoryId = EXTRA.name,
                modifierType = EXTRA,
            )
        }
        return buildList {
            addAll(singleSelects)
            addAll(multiSelects)
        }
    }

    private fun mapMultiSelectOption(
        option: RestaurantMenuItemOption,
        selectedExtraIds: List<String>,
    ): MultiSelectOption {
        return MultiSelectOption(
            id = option.id,
            title = option.name,
            price = if (option.additionalCost > 0.0) CurrencyFormatter.format(option.additionalCost) else "",
            isSelected = option.id in selectedExtraIds,
            calories = option.calories.ifNotEmpty { calories ->
                stringResolver.resolve(
                    MENUDETAIL_CONTENT_CALORIECOUNT,
                    arrayOf(calories),
                )
            },
        )
    }

    private fun mapSingleSelectOption(
        categoryId: String,
        option: RestaurantMenuItemOption,
        selectedExtraIds: List<String>,
    ): SingleSelectOption {
        return SingleSelectOption(
            id = option.id,
            categoryId = categoryId,
            title = option.name,
            imageUrl = option.imageUrl,
            price = if (option.additionalCost > 0.0) CurrencyFormatter.format(option.additionalCost) else "",
            isSelected = option.id in selectedExtraIds,
            calories = option.calories.ifNotEmpty { calories ->
                stringResolver.resolve(
                    MENUDETAIL_CONTENT_CALORIECOUNT,
                    arrayOf(calories),
                )
            },
        )
    }
}
