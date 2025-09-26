package com.sixflags.kmp.dining.presentation.diningpass

import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.domain.restaurant.model.RestaurantMenuItem.RichMenuItem
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.diningpass.model.ApplyCreditAction
import com.sixflags.kmp.dining.presentation.diningpass.model.ApplyCreditAction.ToggleCredit
import com.sixflags.kmp.dining.presentation.diningpass.model.ApplyCreditState
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassMealUiModel
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class ApplyCreditViewModel internal constructor(
    private val bagRepository: BagRepository,
    private val passRepository: PassRepository,
    private val uiMapper: DiningPassUiMapper,
    private val diningPassHandler: DiningPassHandler,
    private val menuHandler: RestaurantMenuHandler,
) : SalientViewModel<ApplyCreditState, ApplyCreditAction>() {
    override fun initialState(): ApplyCreditState = ApplyCreditState.initState()

    init {
        observeData()
    }

    override fun onViewAction(action: ApplyCreditAction) {
        when (action) {
            is ToggleCredit -> toggleCredit(action.itemId)
            else -> confirmSelection()
        }
    }

    private fun observeData() {
        launchScope {
            combine(
                flow = diningPassHandler.availableCredits,
                flow2 = passRepository.observeFolios(),
                flow3 = diningPassHandler.selectedMealUiModel.filterNotNull(),
                flow4 = menuHandler.menuItems,
            ) { availableCredits, folios, selectedMeal, menuItems ->
                onDataChanged(folios, availableCredits, selectedMeal, menuItems)
            }.collect()
        }
    }

    private fun onDataChanged(
        folios: List<Folio>,
        availableCredits: List<FolioDiningPassCredits>,
        selectedMeal: DiningPassMealUiModel,
        menuItems: List<RichMenuItem>,
    ) {
        val menuItemPlanType = menuItems.first { it.id == selectedMeal.itemId }.diningPlanType
        val uiModels = uiMapper.mapCreditsToHolders(folios, availableCredits, menuItemPlanType)
        updateState { state ->
            state.copy(
                passHolders = uiModels,
            )
        }
    }

    private fun toggleCredit(itemId: String) {
        updateState { state ->
            val passHolderList = state.passHolders.toMutableList()
            val selectedItemIndex = passHolderList.indexOfFirst { it.id == itemId }
            val updatedList = passHolderList.mapIndexed { index, uiModel ->
                uiModel.copy(isSelected = selectedItemIndex == index)
            }
            state.copy(
                passHolders = updatedList,
                enableDoneCTA = true,
            )
        }
    }

    private fun confirmSelection() {
        launchScope {
            val mealUiModel = diningPassHandler.selectedMealUiModel.value!!
            val creditId = currentState.passHolders.first { it.isSelected }.creditIds.first()
            val availableCredits = diningPassHandler.availableCredits.value
            val creditToApply = availableCredits
                .flatMap { it.credits }
                .first { it.creditId == creditId }
            bagRepository.addCreditToBag(mealUiModel.indexedLineItemId, creditToApply, mealUiModel.creditItemId)
            updateState { state ->
                state.copy(
                    enableDoneCTA = false,
                    passHolders = state.passHolders.map { it.copy(isSelected = false) },
                )
            }
        }
    }
}
