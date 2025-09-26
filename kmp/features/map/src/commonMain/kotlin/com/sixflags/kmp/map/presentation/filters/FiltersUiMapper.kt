package com.sixflags.kmp.map.presentation.filters

import com.sixflags.kmp.core.domain.map.model.MapCategory
import com.sixflags.kmp.map.presentation.filters.model.FilterUiModel
import com.sixflags.kmp.map.presentation.filters.model.SelectedState
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.ALL
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.NONE
import com.sixflags.kmp.map.presentation.filters.model.SelectedState.PART

internal class FiltersUiMapper {

    fun mapCategories(
        categories: List<MapCategory>,
        selectedIds: List<Int>,
    ): List<FilterUiModel> {
        return categories.map { mapCategory(it, selectedIds) }
    }

    private fun mapCategory(category: MapCategory, selectedIds: List<Int>): FilterUiModel {
        val children = category.children
        return FilterUiModel(
            id = category.id,
            name = category.name,
            children = children.map { mapCategory(it, selectedIds) },
            isSelected = when {
                children.isNotEmpty() && children.all { selectedIds.contains(it.id) } -> ALL
                children.isEmpty() && selectedIds.contains(category.id) -> ALL
                children.any { selectedIds.contains(it.id) } -> PART
                else -> NONE
            },
        )
    }

    fun toggleSelectedState(state: SelectedState): SelectedState {
        return when (state) {
            NONE -> ALL /* Empty checkbox is toggled to checked */
            PART -> ALL /* Partly checked checkbox is toggled to checked */
            ALL -> NONE /* Checked checkbox is toggled to unchecked */
        }
    }
}
