package com.sixflags.kmp.dining.presentation.diningpass

import com.sixflags.kmp.core.api.data.api.foodordering.model.DiningCategoryApiModel
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.restaurant.BagRepository
import com.sixflags.kmp.core.domain.restaurant.model.Bag
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.MEAL
import com.sixflags.kmp.core.domain.restaurant.model.DiningPlanType.SNACK
import com.sixflags.kmp.core.domain.restaurant.model.FolioDiningPassCredits
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.DiningEvents.DiningPassApplied
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.dining.data.model.RestaurantConstants
import com.sixflags.kmp.dining.presentation.RestaurantMenuHandler
import com.sixflags.kmp.dining.presentation.diningpass.model.CreditDetailsUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction.ApplyCredit
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction.ApplyDiningPassComplete
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction.RemoveCredit
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction.SelectCredit
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassState
import com.sixflags.kmp.dining.presentation.diningpass.model.EligibleItemsUiModel

@Suppress("ktlint:standard:max-line-length")
@ImmutableModel
class DiningPassViewModel internal constructor(
    private val bagRepository: BagRepository,
    private val menuHandler: RestaurantMenuHandler,
    private val uiMapper: PassHolderUiMapper,
    private val diningPassHandler: DiningPassHandler,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<DiningPassState, DiningPassAction>() {
    init {
        loadData()
    }

    override fun initialState(): DiningPassState = DiningPassState.initState()

    override fun onViewAction(action: DiningPassAction) {
        when (action) {
            is ApplyCredit -> onApplyCredit(action.eligibleItemsUiModel)
            is RemoveCredit -> onRemoveCredit(action.eligibleItemsUiModel)
            is SelectCredit -> onSelectCredit(action.creditDetailsUiModel)
            DiningPassAction.ClearCredits -> onClearCredits()
            DiningPassAction.DismissPassHolderSheet -> dismissPassHolderSheet()
            ApplyDiningPassComplete -> logDiningPassAppliedAnalyticsEvent()
        }
    }

    private fun loadData() {
        launchScope {
            updateState { state -> state.copy(inProgress = true) }
            // Get bag right up so we can at least populate the menu content, while we wait
            // for the API to retrieve the total available credits
            bagRepository.getBag().onSuccess { bag ->
                onDataChange(bag, emptyList(), isLoading = true)
            }
            bagRepository.getAvailableDiningPassCredits()
                .onSuccess { availableCredits -> observeBagChanges(availableCredits) }
                .onError { observeBagChanges(emptyList()) }
        }
    }

    private suspend fun observeBagChanges(availableCredits: List<FolioDiningPassCredits>) {
        bagRepository.observeBag().collect { bag ->
            onDataChange(bag, availableCredits)
        }
    }

    private suspend fun onDataChange(
        bag: Bag,
        availableCredits: List<FolioDiningPassCredits>,
        isLoading: Boolean = false,
    ) {
        // Post the current available credits, ensuring to deduct any current credits that
        // are already added to the bag.
        diningPassHandler.postDiningCredits(availableCredits.deductBagCredits(bag))

        val menuItems = menuHandler.menuItems.value
        // We need to get the sum of all credits across each of the passes/folios then subtract
        // the total number of added credits to the bag to get a live count of what the remaining
        // balance is. This keeps a running tally of credits as they are added to each bag item.
        val totalMealAvailable = availableCredits.getCreditCount(MEAL)
        val totalSnackAvailable = availableCredits.getCreditCount(SNACK)
        val mealCreditsInBag = bag.addedCredits.count { it.creditType == MEAL }
        val snackCreditsInBag = bag.addedCredits.count { it.creditType == SNACK }
        val liveMealAvailable = totalMealAvailable - mealCreditsInBag
        val liveSnackAvailable = totalSnackAvailable - snackCreditsInBag
        val newPassHolders =
            uiMapper.mapPassHolders(
                bag = bag,
                menuItems = menuItems,
                hasMealCredits = liveMealAvailable > 0,
                hasSnackCredits = liveSnackAvailable > 0,
                availableCredits = availableCredits,
            )
        val prevPassHolders = currentState.passHolders
        val passHolders =
            prevPassHolders.ifEmpty {
                newPassHolders
            }

        val isCreditSelected =
            passHolders.any {
                it.credits.any { credit ->
                    credit.eligibleItems.any { item -> item.isSelected }
                }
            }

        // we don't need to wait for the API to return the available credits to update the UI
        val mealItems =
            uiMapper.mapSelectedCredits(
                bag = bag,
                menuItems = menuItems,
            )

        updateState { state ->
            state.copy(
                mealItems = mealItems,
                passHolders = passHolders,
                mealCreditCount = liveMealAvailable,
                snackCreditCount = liveSnackAvailable,
                inProgress = isLoading,
                // Ensure we close the sheet every time a change is made to the credits.
                displayPassHolderSheet = false,
                isCreditSelected = isCreditSelected,
            )
        }
    }

    private fun onSelectCredit(creditDetailsUiModel: CreditDetailsUiModel) {
        updateState { state ->
            val updatedList =
                state.passHolders.map { passHolder ->
                    val newCredits =
                        passHolder.credits.map { credit ->
                            if (credit.creditId == creditDetailsUiModel.creditId) {
                                val newCredit = credit.copy(isSelected = !creditDetailsUiModel.isSelected)
                                val items =
                                    newCredit.eligibleItems.map { item ->
                                        if (!newCredit.isSelected && item.isSelected) {
                                            onRemoveCredit(item)
                                            item.copy(isSelected = false)
                                        } else {
                                            item
                                        }
                                    }
                                newCredit.copy(eligibleItems = items)
                            } else {
                                credit
                            }
                        }
                    passHolder.copy(credits = newCredits)
                }
            state.copy(passHolders = updatedList)
        }
    }

    private fun onApplyCredit(eligibleItemsUiModel: EligibleItemsUiModel) {
        launchScope {
            val uiModel = eligibleItemsUiModel.diningPassMealUiModel
            val creditToApply =
                diningPassHandler.availableCredits.value
                    .flatMap { it.credits }
                    .firstOrNull { it.creditId == eligibleItemsUiModel.creditId }
            creditToApply?.let {
                bagRepository.addCreditToBag(uiModel.indexedLineItemId, creditToApply, uiModel.creditItemId)
                selectUnselectItems(eligibleItemsUiModel)
            }
        }
    }

    private fun onRemoveCredit(eligibleItemsUiModel: EligibleItemsUiModel) {
        launchScope {
            bagRepository.removeCreditFromBag(eligibleItemsUiModel.diningPassMealUiModel.creditItemId)
            selectUnselectItems(eligibleItemsUiModel)
        }
    }

    private fun onClearCredits() {
        launchScope {
            bagRepository.clearCredits()
            updateState {
                initialState()
            }
        }
    }

    private fun dismissPassHolderSheet() {
        updateState { state ->
            state.copy(
                displayPassHolderSheet = false,
            )
        }
    }

    private fun selectUnselectItems(eligibleItemsUiModel: EligibleItemsUiModel) {
        updateState { state ->
            val updatedList =
                state.passHolders.map { passHolder ->
                    val newCredits =
                        passHolder.credits.map { credits ->
                            val newEligibleItems =
                                credits.eligibleItems.map { eligibleItem ->
                                    if (eligibleItem == eligibleItemsUiModel) {
                                        eligibleItem.copy(isSelected = !eligibleItemsUiModel.isSelected)
                                    } else {
                                        val enableCTA =
                                            if (eligibleItem.diningPlanType == RestaurantConstants.DINING_PLAN_SNACK) {
                                                credits.type == DiningCategoryApiModel.SNACK.diningCategoryName ||
                                                    credits.type == DiningCategoryApiModel.MEAL.diningCategoryName
                                            } else {
                                                credits.type == DiningCategoryApiModel.MEAL.diningCategoryName
                                            }
                                        if (credits.creditId == eligibleItemsUiModel.creditId) {
                                            eligibleItem.copy(enableCTA = eligibleItemsUiModel.isSelected && enableCTA)
                                        } else {
                                            val enableItem =
                                                if (eligibleItem.creditItemId == eligibleItemsUiModel.creditItemId) {
                                                    eligibleItemsUiModel.isSelected
                                                } else {
                                                    eligibleItem.enableCTA
                                                }
                                            eligibleItem.copy(enableCTA = enableCTA && enableItem)
                                        }
                                    }
                                }
                            if (newEligibleItems.any { it.isSelected }) {
                                val newItems =
                                    newEligibleItems.map {
                                        if (it.isSelected) {
                                            it.copy(enableCTA = true)
                                        } else {
                                            it.copy(enableCTA = false)
                                        }
                                    }
                                credits.copy(eligibleItems = newItems)
                            } else {
                                val newItems =
                                    newEligibleItems.map {
                                        if (state.passHolders.any { passHolder ->
                                                passHolder.credits.any { credit ->
                                                    credit.eligibleItems.any { item ->
                                                        item.creditItemId == it.creditItemId && item.isSelected && item != eligibleItemsUiModel
                                                    }
                                                }
                                            }
                                        ) {
                                            it.copy(enableCTA = false)
                                        } else {
                                            it
                                        }
                                    }
                                credits.copy(eligibleItems = newItems)
                            }
                        }
                    passHolder.copy(credits = newCredits)
                }
            val isApplyButtonEnabled =
                updatedList.any {
                    it.credits.any { newCredits ->
                        newCredits.eligibleItems.any { item -> item.isSelected }
                    }
                }
            state.copy(passHolders = updatedList, isCreditSelected = isApplyButtonEnabled)
        }
    }

    /**
     * Iterates through the list of credits deducting the quantity of credits that have been added to
     * the [bag]. This keeps an up to date list of the current available credits that have
     * not yet been redeemed.
     */
    private fun List<FolioDiningPassCredits>.deductBagCredits(bag: Bag): List<FolioDiningPassCredits> {
        val addedCreditIds = bag.addedCredits.map { it.creditItemId }
        return map { folioCredits ->
            val credits = folioCredits.credits.toMutableList()
            credits.removeAll { it.creditId in addedCreditIds }
            folioCredits.copy(
                credits = credits,
            )
        }
    }

    private fun List<FolioDiningPassCredits>.getCreditCount(type: DiningPlanType): Int {
        return sumOf { folioCredit ->
            folioCredit.credits.count { credit -> credit.creditType == type }
        }
    }

    private fun logDiningPassAppliedAnalyticsEvent() {
        analyticsHandler.logEvent(
            DiningPassApplied(
                foodCount = currentState.mealItems.size.toString(),
                restaurant = menuHandler.selectedRestaurant.value!!,
                mealCredit = currentState.mealCreditCount.toString(),
                snackCredit = currentState.snackCreditCount.toString(),
            ),
        )
    }
}
