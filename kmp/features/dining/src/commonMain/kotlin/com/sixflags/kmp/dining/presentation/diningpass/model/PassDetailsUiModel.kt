package com.sixflags.kmp.dining.presentation.diningpass.model

data class PassDetailsUiModel(
    val title: String,
    val credits: List<CreditDetailsUiModel>,
    val mealCreditCount: Int,
    val snackCreditCount: Int,
)

data class CreditDetailsUiModel(
    val type: String,
    val creditId: String,
    val title: String,
    val status: UiCreditStatus,
    val eligibleItems: List<EligibleItemsUiModel>,
    val isSelected: Boolean = false,
)

data class EligibleItemsUiModel(
    val indexedId: String,
    val id: String,
    val title: String,
    val quantity: Int,
    val price: String,
    val uuid: String,
    val diningPlanType: String,
    val enableCTA: Boolean,
    val isSelected: Boolean = false,
    val creditId: String,
    val diningPassMealUiModel: DiningPassMealUiModel,
    val creditItemId: String,
)

data class UiCreditStatus(val type: UiCreditType, var subtitle: String = "")

enum class UiCreditType {
    REDEEMED,
    COOLING_OFF,
    AVAILABLE,
    UNAVAILABLE,
    UNEXPECTED,
}
