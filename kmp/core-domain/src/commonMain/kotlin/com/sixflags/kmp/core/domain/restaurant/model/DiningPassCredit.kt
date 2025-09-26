package com.sixflags.kmp.core.domain.restaurant.model

data class FolioDiningPassCredits(
    val folioId: String,
    val credits: List<DiningPassCredit>,
    val passHolderDetails: PassHolderDetails,
)

/**
 * Although credits have a [value] in cents, this is not reflected on the UI as this is not the
 * true monetary value of the credit. Credits can be redeemed against SNACKs or MEALs regardless
 * of its [value] as specified here.
 */
data class DiningPassCredit(
    val folioId: String,
    val creditId: String,
    val creditType: DiningPlanType,
    val tenderType: String,
    val value: Int,
)
