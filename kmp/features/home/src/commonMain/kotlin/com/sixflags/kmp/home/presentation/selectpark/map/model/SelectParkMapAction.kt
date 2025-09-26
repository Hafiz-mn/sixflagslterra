package com.sixflags.kmp.home.presentation.selectpark.map.model

import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction
import com.sixflags.kmp.home.presentation.selectpark.model.SelectParkItem.SelectParkUiModel

sealed class SelectParkMapAction : ViewAction {

    data class SelectPark(val selectedPark: SelectParkUiModel) : SelectParkMapAction()

    data class ExplorePark(val selectedPark: SelectParkUiModel) : SelectParkMapAction()

    data object ClearSelectedPark : SelectParkMapAction()
}
