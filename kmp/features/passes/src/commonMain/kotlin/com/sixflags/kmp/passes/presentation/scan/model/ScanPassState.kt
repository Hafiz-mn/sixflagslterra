package com.sixflags.kmp.passes.presentation.scan.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewState

/**
 * @param barcodeInput Populates the barcode input text field with the barcode number (if the user is inputting this manually)
 * @param shouldDisplayBarcodeInput true when the barcode input text field should be displayed
 * @param shouldNavigateBack true when the add pass flow has completed and the screen should navigate back.
 * @param pillText The text to be displayed in the pill below the scan area
 * @param scanPassDialogState The state of the dialog which appears from the bottom of the screen
 */
@ImmutableModel
data class ScanPassState internal constructor(
    val barcodeInput: String,
    val shouldDisplayBarcodeInput: Boolean,
    val shouldNavigateBack: Boolean,
    val pillText: String,
    val scanPassDialogState: ScanPassDialogState,
    val enableContinueCta: Boolean,
    val shouldDisplayUpdatePassDialog: Boolean,
    val shouldDisplayLookupScreenButton: Boolean,
) : ViewState {
    companion object {
        fun initState() = ScanPassState(
            barcodeInput = "",
            shouldDisplayBarcodeInput = false,
            shouldNavigateBack = false,
            pillText = "",
            scanPassDialogState = ScanPassDialogState.Hidden,
            enableContinueCta = false,
            shouldDisplayUpdatePassDialog = false,
            shouldDisplayLookupScreenButton = true,
        )
    }
}

@ImmutableModel
sealed class ScanPassDialogState {

    /** The dialog should be hidden from the UI */
    @ImmutableModel
    data object Hidden : ScanPassDialogState()

    /** The dialog should present the user input UI */
    @ImmutableModel
    data class NameInput(
        val name: String?,
        val inProgress: Boolean,
    ) : ScanPassDialogState()

    /** The dialog should present the success UI */
    @ImmutableModel
    data class AddPassSuccess(val passName: String) : ScanPassDialogState()

    /** The dialog should present the failed UI */
    @ImmutableModel
    data class AddPassFail(val reason: String) : ScanPassDialogState()
}
