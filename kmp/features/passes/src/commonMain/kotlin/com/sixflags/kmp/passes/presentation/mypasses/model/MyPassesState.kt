package com.sixflags.kmp.passes.presentation.mypasses.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState
import com.sixflags.kmp.core.ui.service.model.DeviceWalletItem
import com.sixflags.kmp.passes.presentation.model.PassUiModel
import com.sixflags.kmp.passes.presentation.model.SpeedyEditPlatesUiModel
import com.sixflags.kmp.passes.presentation.model.TicketUiModel

/**
 * @param inProgress true when the screen is in a loading state
 * @param isRefreshing true when the screen is in a refreshing state - typically from a pull refresh
 * @param chatUrl null if no park is currently selected.
 */
@ImmutableModel
data class MyPassesState internal constructor(
    val inProgress: Boolean,
    val error: String?,
    val filters: List<MyPassesFilterUiModel>,
    val gamingTickets: List<TicketUiModel>,
    val passes: List<PassUiModel>,
    val addOns: List<AddOnUiModel>,
    val addOnsStoreUrl: String,
    val snackState: SnackState,
    val isRefreshing: Boolean,
    val deviceWalletItem: DeviceWalletItem?,
    val selectedReservationId: Long?,
    val chatUrl: String?,
    val detailsForm: List<FormInput<EditLicensePlateInputId>>?,
    val inputLicensePlateSelected: FormInput<EditLicensePlateInputId>?,
    val speedyFolioId: String,
    val isSpeedyEditEnable: Boolean,
    val dialogState: DialogState,
    val speedyCarouselDialogState: DialogState,
    val speedyEditPlatesUiModel: SpeedyEditPlatesUiModel?,
    val shouldShowSpeedy: Boolean,
    val hasAccessSpeedyLogo: Boolean,
) : ViewState {
    companion object {
        fun initState() = MyPassesState(
            inProgress = false,
            error = null,
            filters = emptyList(),
            gamingTickets = emptyList(),
            passes = emptyList(),
            addOns = emptyList(),
            addOnsStoreUrl = "",
            snackState = SnackState.None,
            isRefreshing = false,
            deviceWalletItem = null,
            selectedReservationId = null,
            chatUrl = "",
            detailsForm = emptyList(),
            inputLicensePlateSelected = FormInput(id = EditLicensePlateInputId.LICENSE_PLATE_ONE, label = ""),
            speedyFolioId = "",
            isSpeedyEditEnable = true,
            dialogState = DialogState.None,
            speedyCarouselDialogState = DialogState.None,
            speedyEditPlatesUiModel = null,
            shouldShowSpeedy = false,
            hasAccessSpeedyLogo = false,
        )
    }
}
