package com.sixflags.kmp.passes.presentation.scan

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.PassExistsException
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.UploadPassCompleted
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.UploadPassStarted
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.INPUT_METHOD_SCAN
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.INPUT_METHOD_TYPE
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SCANPASS_ACTION_ENTERMANUALLY
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SCANPASS_ACTION_SCANPASS
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.SCANPASS_ERROR_INVALIDBARCODE
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.PassUpdated
import com.sixflags.kmp.core.ui.model.RootDestination.ParkHome
import com.sixflags.kmp.core.ui.model.RootDestinationChange
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.utils.RemoteConfigHelper
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.BarcodeDetected
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.CancelUpdatePass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ConfirmPass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ConfirmUpdatePass
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ContinueToPark
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.SetBarcode
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.SetName
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassAction.ToggleBarcodeScanner
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.AddPassFail
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.AddPassSuccess
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassDialogState.NameInput
import com.sixflags.kmp.passes.presentation.scan.model.ScanPassState

@ImmutableModel
class ScanPassViewModel internal constructor(
    private val passRepository: PassRepository,
    private val errorHandler: ErrorHandler,
    private val stringResolver: StringResolver,
    private val eventBus: EventBus,
    private val parkRepository: ParkRepository,
    private val analyticsHandler: AnalyticsHandler,
    private val remoteConfigHelper: RemoteConfigHelper,
) : SalientViewModel<ScanPassState, ScanPassAction>() {

    private var existingFolioId: String? = null
    private var folio: Folio? = null

    init {
        launchScope {
            parkRepository.observeSelectedPark().collect { park ->
                updateState { state ->
                    state.copy(
                        pillText = stringResolver.resolve(SCANPASS_ACTION_ENTERMANUALLY),
                        shouldDisplayLookupScreenButton = !remoteConfigHelper.shouldParkUseNewWalletFeature(
                            park?.id,
                        ),
                    )
                }
                analyticsHandler.logEvent(UploadPassStarted(park = park))
            }
        }
    }

    override fun initialState(): ScanPassState = ScanPassState.initState()

    override fun onViewAction(action: ScanPassAction) {
        when (action) {
            is BarcodeDetected -> onBarcodeDetected(action.barcodeValue)
            is SetBarcode -> setBarcode(action.input)
            is SetName -> setName(action.input)
            is ToggleBarcodeScanner -> toggleBarcodeScanner()
            ConfirmPass -> onConfirmPass()
            ContinueToPark -> onContinueToPark()
            ConfirmUpdatePass -> onUpdatePass()
            CancelUpdatePass -> restartFlow()
            /* RestartScan */
            else -> restartFlow()
        }
    }

    private fun restartFlow() {
        folio = null
        existingFolioId = null
        updateState {
            initialState().copy(
                pillText = stringResolver.resolve(SCANPASS_ACTION_ENTERMANUALLY),
                barcodeInput = "",
                shouldDisplayBarcodeInput = false,
            )
        }
    }

    private fun onBarcodeDetected(barcodeId: String) {
        val formattedId = barcodeId.filter { it.isDigit() || it.isLetter() }
        if (formattedId.length >= MIN_BARCODE_LENGTH) {
            updateState { state ->
                state.copy(
                    scanPassDialogState = NameInput("", inProgress = false),
                    barcodeInput = formattedId,
                )
            }
            analyticsHandler.logEvent(
                UploadPassCompleted(
                    inputMethod = INPUT_METHOD_SCAN,
                    isSuccessful = true,
                ),
            )
        } else {
            handleError(reason = stringResolver.resolve(SCANPASS_ERROR_INVALIDBARCODE))
            analyticsHandler.logEvent(
                UploadPassCompleted(
                    inputMethod = INPUT_METHOD_SCAN,
                    isSuccessful = false,
                ),
            )
        }
    }

    private fun onConfirmPass() {
        val dialogState = currentState.scanPassDialogState as NameInput
        updateState { state ->
            state.copy(
                scanPassDialogState = dialogState.copy(inProgress = true),
            )
        }
        launchScope {
            passRepository.findFolio(
                mediaNumber = currentState.barcodeInput,
                lastName = dialogState.name,
                parkId = parkRepository.getSelectedPark().result,
            ).onSuccess { folio -> onFolioAdded(folio) }.onError(::handleError)
        }
    }

    private fun onFolioAdded(folio: Folio) {
        this.folio = folio
        updateState { state ->
            state.copy(
                scanPassDialogState = AddPassSuccess(folio.name),
                shouldDisplayUpdatePassDialog = false,
            )
        }
        analyticsHandler.logEvent(
            UploadPassCompleted(
                inputMethod = INPUT_METHOD_TYPE,
                isSuccessful = true,
            ),
        )
    }

    private fun setBarcode(input: String) {
        val formattedInput = input.filter { it.isDigit() || it.isLetter() }
        updateState { state ->
            state.copy(
                barcodeInput = formattedInput,
                enableContinueCta = formattedInput.count() >= MIN_BARCODE_LENGTH,
            )
        }
    }

    private fun setName(input: String) {
        updateState { state ->
            val dialogState = state.scanPassDialogState as NameInput
            state.copy(
                scanPassDialogState = dialogState.copy(name = input),
            )
        }
    }

    private fun toggleBarcodeScanner() {
        updateState { state ->
            state.copy(
                shouldDisplayBarcodeInput = !state.shouldDisplayBarcodeInput,
                pillText = if (state.shouldDisplayBarcodeInput) {
                    stringResolver.resolve(SCANPASS_ACTION_ENTERMANUALLY)
                } else {
                    stringResolver.resolve(SCANPASS_ACTION_SCANPASS)
                },
            )
        }
    }

    private fun onContinueToPark() {
        launchScope {
            // Safe double bang as we should always have a pass before getting here
            val parkId = folio!!.homeParkId
            parkRepository.setSelectedPark(parkId)
            eventBus.sendEvent(
                RootDestinationChange(destination = ParkHome(parkId)),
            )
        }
    }

    private fun onUpdatePass() {
        val folioId = existingFolioId!!
        val mediaNumber = currentState.barcodeInput.trim()
        launchScope {
            passRepository.updateFolioMedia(
                folioId = folioId,
                mediaNumber = mediaNumber,
            ).onSuccess {
                updateState { state ->
                    state.copy(
                        shouldNavigateBack = true,
                    )
                }
                eventBus.sendEvent(PassUpdated(folioId = folioId))
            }
        }
    }

    private fun displayUpdatePassDialog() {
        updateState { state ->
            state.copy(
                shouldDisplayUpdatePassDialog = true,
            )
        }
    }

    private fun handlePassExistsException(error: RepositoryError, exception: PassExistsException) {
        existingFolioId = exception.folioId
        if (exception.hasSameMedia) {
            handleError(reason = errorHandler.getErrorMessage(error))
        } else {
            displayUpdatePassDialog()
        }
    }

    private fun handleError(error: RepositoryError) {
        when (val exception = error.cause) {
            is PassExistsException -> handlePassExistsException(error, exception)
            else -> handleError(reason = errorHandler.getErrorMessage(error))
        }
        analyticsHandler.logEvent(
            UploadPassCompleted(
                inputMethod = INPUT_METHOD_TYPE,
                isSuccessful = false,
            ),
        )
    }

    private fun handleError(reason: String) {
        updateState { state ->
            state.copy(
                scanPassDialogState = AddPassFail(reason = reason),
                shouldDisplayBarcodeInput = false,
            )
        }
    }
}

private const val MIN_BARCODE_LENGTH = 8
