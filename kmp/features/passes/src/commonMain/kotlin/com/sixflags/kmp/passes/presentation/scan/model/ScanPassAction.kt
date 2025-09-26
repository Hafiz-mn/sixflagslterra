package com.sixflags.kmp.passes.presentation.scan.model

import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.model.ViewAction

sealed class ScanPassAction : ViewAction {

    /** Invoked when the barcode scanner has detected a barcode */
    @ImmutableModel
    data class BarcodeDetected(val barcodeValue: String) : ScanPassAction()

    /** Invoked when the user inputs into the barcode input text field */
    data class SetBarcode(val input: String) : ScanPassAction()

    /** Invoked when the user inputs into the name input text field */
    data class SetName(val input: String) : ScanPassAction()

    /** Invoked when the user submits their name */
    data object ConfirmPass : ScanPassAction()

    /** Invoked when the user clicks the try again button on scan screen */
    data object RestartScan : ScanPassAction()

    /** Invoked when the user clicks to switch between barcode scanning or manual text input */
    data object ToggleBarcodeScanner : ScanPassAction()

    /** Invoked when the user clicks Continue To Park CTA */
    data object ContinueToPark : ScanPassAction()

    data object CancelUpdatePass : ScanPassAction()

    data object ConfirmUpdatePass : ScanPassAction()
}
