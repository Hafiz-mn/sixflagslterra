package com.sixflags.kmp.passes.presentation.passbenefits.model

import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.core.ui.service.model.DeviceWalletItem
import com.sixflags.kmp.passes.presentation.model.DropDownUiModel
import com.sixflags.kmp.passes.presentation.model.PassUiModel

@ImmutableModel
data class PassBenefitsState(
    val inProgress: Boolean,
    val errorMessage: String?,
    val pass: PassUiModel?,
    val benefitsHeader: String,
    val activeBenefits: List<PassBenefitListItem>,
    val inactiveBenefits: List<PassBenefitListItem>,
    val couponsInProgress: Boolean,
    val coupons: List<CouponCategoryUiModel>,
    val deviceWalletItem: DeviceWalletItem?,
    val dialogState: DialogState,
    val shouldNavigateHomeScreen: Boolean,
    val listParks: List<DropDownUiModel>,
    val couponsPreview: List<CouponPreview>,
    val parkSelected: DropDownUiModel,
    val dropDownParkSelected: Int,
) : ViewState {
    companion object {
        fun initState() = PassBenefitsState(
            inProgress = false,
            couponsInProgress = false,
            errorMessage = null,
            pass = null,
            benefitsHeader = "",
            activeBenefits = emptyList(),
            inactiveBenefits = emptyList(),
            coupons = emptyList(),
            deviceWalletItem = null,
            dialogState = DialogState.None,
            shouldNavigateHomeScreen = false,
            listParks = emptyList(),
            couponsPreview = emptyList(),
            parkSelected = DropDownUiModel(0, ""),
            dropDownParkSelected = 0,
        )
    }
}
