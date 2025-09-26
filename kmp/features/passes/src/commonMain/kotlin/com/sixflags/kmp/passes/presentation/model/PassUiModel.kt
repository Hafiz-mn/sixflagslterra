package com.sixflags.kmp.passes.presentation.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.mypasses.model.PassType

@ImmutableModel
data class PassUiModel(
    val folioId: String,
    val ownerName: String,
    val passName: String,
    val mediaNumber: String,
    val expiryDate: String?,
    val passColor: PassColorUiModel,
    val showUpdatedPill: Boolean,
    val hasSpeedyAssociated: Boolean,
    val speedyRedeemableId: String?,
    val passType: PassType,
    val dataForms: List<FormInput<EditLicensePlateInputId>>,
    val isFolioActive: Boolean,
    val isExpired: Boolean,
    val isUsed: Boolean,
    val isNewPass: Boolean,
    val hasBenefitsToShow: Boolean,
)

fun com.sixflags.kmp.core.domain.model.PassType.toSharedPassType(): PassType {
    return when (this) {
        com.sixflags.kmp.core.domain.model.PassType.DINING -> PassType.DINING
        com.sixflags.kmp.core.domain.model.PassType.DAY -> PassType.DAY
        com.sixflags.kmp.core.domain.model.PassType.SEASON -> PassType.SEASON
        com.sixflags.kmp.core.domain.model.PassType.EVENT -> PassType.EVENT
        com.sixflags.kmp.core.domain.model.PassType.MEMBERSHIP -> PassType.MEMBERSHIP
        else -> PassType.OTHER
    }
}
