package com.sixflags.kmp.dining.presentation.diningpass.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

@ImmutableModel
data class DiningPassState(
    val inProgress: Boolean,
    val passHolders: List<PassDetailsUiModel>,
    val isCreditSelected: Boolean,
    val mealCreditCount: Int,
    val snackCreditCount: Int,
    val mealItems: List<DiningPassMealUiModel>,
    val displayPassHolderSheet: Boolean,
) : ViewState {
    companion object {
        fun initState() = DiningPassState(
            passHolders = emptyList(),
            isCreditSelected = false,
            inProgress = false,
            mealCreditCount = 0,
            snackCreditCount = 0,
            mealItems = emptyList(),
            displayPassHolderSheet = false,
        )
    }
}
