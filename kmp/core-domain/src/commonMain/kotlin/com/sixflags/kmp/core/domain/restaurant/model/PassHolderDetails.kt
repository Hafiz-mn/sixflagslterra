package com.sixflags.kmp.core.domain.restaurant.model

data class PassHolderDetails(
    val title: String,
    val credits: List<CreditDetailsModel>,
)

data class CreditDetailsModel(
    val creditId: String,
    val type: String,
    val status: CreditStatus,
    val eligibleItems: List<EligibleItemsModel>,
)

data class EligibleItemsModel(
    val title: String,
    val quantity: Int,
    val price: Double,
    val uuid: String,
    val diningPlanType: String,
    val creditItemId: String,
)

data class CreditStatus(val type: CreditType, var remainingMinutes: Int = 0)

enum class CreditType {
    REDEEMED,
    COOLING_OFF,
    AVAILABLE,
    UNAVAILABLE,
    UNEXPECTED,
}
