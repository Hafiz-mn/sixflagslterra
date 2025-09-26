package com.sixflags.kmp.dining.presentation.diningpass

import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassMealUiModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

internal class DiningPassHandler {

    private val _availableCredits = MutableStateFlow<List<FolioDiningPassCredits>>(emptyList())
    val availableCredits = _availableCredits.asStateFlow()

    private val _selectedMealUiModel = MutableStateFlow<DiningPassMealUiModel?>(null)
    val selectedMealUiModel = _selectedMealUiModel.asStateFlow()

    suspend fun postDiningCredits(credits: List<FolioDiningPassCredits>) {
        _availableCredits.emit(credits)
    }

    suspend fun postSelectedMeal(uiModel: DiningPassMealUiModel) {
        _selectedMealUiModel.emit(uiModel)
    }
}
