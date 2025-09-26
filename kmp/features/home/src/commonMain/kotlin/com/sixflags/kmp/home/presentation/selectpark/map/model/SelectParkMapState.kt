package com.sixflags.kmp.home.presentation.selectpark.map.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.LocationUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel

@ImmutableModel
data class SelectParkMapState internal constructor(
    val inProgress: Boolean,
    val errorMessage: String?,
    val parks: List<SelectParkItem>,
    val selectedPark: SelectParkUiModel?,
    val userLocation: LocationUiModel?,
) : ViewState {
    companion object {
        fun initState() = SelectParkMapState(
            inProgress = false,
            errorMessage = null,
            parks = emptyList(),
            selectedPark = null,
            userLocation = null,
        )
    }
}
