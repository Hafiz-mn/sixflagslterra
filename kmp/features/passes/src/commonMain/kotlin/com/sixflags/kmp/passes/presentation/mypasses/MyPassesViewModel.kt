package com.sixflags.kmp.passes.presentation.mypasses

import com.sixflags.kmp.core.api.data.api.core.addTrackingParams
import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.gaming.GamingRepository
import com.sixflags.kmp.core.domain.gaming.model.GamingReservation
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.model.PassLevel
import com.sixflags.kmp.core.domain.model.PassType
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.extensions.ListItemsModifier
import com.sixflags.kmp.core.extensions.updateWhere
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_ALERT_PASSUPDATED
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_ERROR_ADDWALLET
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.core.ui.model.PassUpdated
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.DINING_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.FLASH_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnTypeUiModel.PARKING_PASS
import com.sixflags.kmp.core.ui.presentation.core.model.AddOnUiModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.Companion.LENGTH_SHORT
import com.sixflags.kmp.core.ui.service.DeviceWalletService
import com.sixflags.kmp.core.utils.EventBus
import com.sixflags.kmp.core.utils.GamingReservationHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.core.utils.getFilteredEvents
import com.sixflags.kmp.passes.presentation.PassesUiMapper
import com.sixflags.kmp.passes.presentation.mypasses.model.EditLicensePlateInputId
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.AddToWallet
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesAction.FilterPasses
import com.sixflags.kmp.passes.presentation.mypasses.model.MyPassesState
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.ALL
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.DAY
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.EVENT
import com.sixflags.kmp.passes.presentation.mypasses.model.PassFilter.SEASON
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.collect
import kotlinx.coroutines.flow.combine

@Suppress("ktlint:standard:max-line-length")
@ImmutableModel
class MyPassesViewModel internal constructor(
    args: Args,
    private val passRepository: PassRepository,
    private val uiMapper: PassesUiMapper,
    private val parkRepository: ParkRepository,
    private val gamingRepository: GamingRepository,
    private val eventBus: EventBus,
    private val stringResolver: StringResolver,
    private val deviceWalletService: DeviceWalletService,
    private val gamingReservationHandler: GamingReservationHandler,
    private val settingsDao: SettingsDao,
) : SalientViewModel<MyPassesState, MyPassesAction>() {
    private var observeDataJob: Job? = null
    private var updatedFolioId: String? = null
    private lateinit var unfilteredFolios: List<Folio>
    private lateinit var unfilteredGamingReservations: List<GamingReservation>
    private var qmSID: String = ""
    private var qmUID: String = ""

    data class Args(
        val folioId: String?,
        val inputId: EditLicensePlateInputId?,
    )

    init {
        getSessionData()
        loadPasses()
        observeEvents()
        loadEditLicensePlateForm(args.folioId, args.inputId)
    }

    override fun initialState(): MyPassesState = MyPassesState.initState()

    override fun onViewAction(action: MyPassesAction) {
        when (action) {
            is FilterPasses -> filterPasses(action.filter)
            is AddToWallet -> onAddToWallet(action.folioId)
            is MyPassesAction.UpdateLicensePlate -> {
                updateSpeedyLicensePlates(
                    action.redeemableId,
                    action.licensePlate,
                    action.licensePlate2,
                )
            }

            is MyPassesAction.OnLicensePlateTextChange -> updateFormInputValue(
                action.editLicensePlateInputId,
                action.licensePlate,
            )

            is MyPassesAction.ValidateSpeedyLicensePlate -> validateLicensePlates(action.folioId)
            is MyPassesAction.UpdateLicensePlateFormInput -> updateLicenseFormInputSelected(action.licenseFormInput)
            is MyPassesAction.OpenSpeedyDialog -> openSpeedyDialog(
                action.mediaNumber,
                action.navigateToSeasonUrl,
            )

            is MyPassesAction.DisplayRemovePassDialog -> displayRemovePassDialog(action.folioId)
            // is Refresh
            else -> loadPasses(isRefresh = true)
        }
    }

    private fun loadEditLicensePlateForm(
        folioId: String?,
        inputId: EditLicensePlateInputId?,
    ) {
        updateState { state ->
            state.copy(
                inputLicensePlateSelected = state.passes.firstOrNull { it.speedyRedeemableId == folioId }
                    ?.let {
                        it.dataForms.firstOrNull { it.id == inputId }
                    },
            )
        }
    }

    private fun openSpeedyDialog(
        mediaNumber: String,
        navigateToSpeedySeasonUrl: () -> Unit,
    ) {
        updateState { state ->
            state.copy(
                speedyCarouselDialogState = DialogState.MessageWithActions(
                    title = stringResolver.resolve(StringAssetIdentifiers.SPEEDYPASS_ALERT_TITLE),
                    message = stringResolver.resolve(
                        StringAssetIdentifiers.SPEEDYPASS_ALERT_CONTENT,
                        arrayOf(mediaNumber),
                    ),
                    primaryAction = navigateToSpeedySeasonUrl,
                    secondaryAction = ::onCancelCarouselNavigateBack,
                ),
            )
        }
    }

    private fun validateFormAndContinue(
        redeemableId: String,
        licensePlate: String?,
        licensePlate2: String?,
    ) {
        val validateForm = getValidatedForm()

        if (validateForm?.error != null) {
            updateState { state ->
                state.copy(
                    inputLicensePlateSelected = validateForm,
                )
            }
        } else {
            launchScope {
                passRepository.updateSpeedyLicensePlate(
                    redeemableId,
                    licensePlate,
                    licensePlate2,
                ).onSuccess {
                    openMyPassesDialog(it.message.toString())
                }.onError {
                    openMyPassesDialog(it.message.toString())
                }
            }
        }
    }

    private fun getValidatedForm() = currentState.inputLicensePlateSelected?.let {
        it.copy(error = it.validate())
    }

    private fun openMyPassesDialog(message: String) {
        updateState { state ->
            state.copy(
                dialogState = DialogState.MessageWithActions(
                    title = stringResolver.resolve(StringAssetIdentifiers.ADDON_SPEEDYPASS_TITLE),
                    message = message,
                    primaryAction = ::onCancelNavigateBack,
                    secondaryAction = ::onCancelNavigateBack,
                ),
            )
        }
    }

    private fun onCancelNavigateBack() {
        updateState { state ->
            state.copy(
                dialogState = DialogState.None,
            )
        }
    }

    private fun onCancelCarouselNavigateBack() {
        updateState { state ->
            state.copy(
                speedyCarouselDialogState = DialogState.None,
            )
        }
    }

    private fun validateLicensePlates(folioId: String?) {
        launchScope {
            if (folioId != null) {
                passRepository.validateEditSpeedyLicensePlate(
                    folioId,
                ).onSuccess {
                    updateState { state ->
                        state.copy(
                            isSpeedyEditEnable = it.isEditable,
                            speedyFolioId = folioId,
                            detailsForm = state.passes.firstOrNull {
                                it.speedyRedeemableId == folioId
                            }?.dataForms,
                        )
                    }
                }
            }
        }
    }

    private fun updateLicenseFormInputSelected(formInput: FormInput<EditLicensePlateInputId>) {
        updateState { state ->
            state.copy(
                inputLicensePlateSelected = formInput,
            )
        }
    }

    private fun observeEvents() {
        launchScope {
            eventBus.getFilteredEvents<PassUpdated>().collect { passUpdatedEvent ->
                onPassUpdated(passUpdatedEvent.folioId)
            }
        }
    }

    private fun updateFormInputValue(
        id: EditLicensePlateInputId,
        value: String,
    ) {
        updateState { state ->
            state.copy(
                detailsForm = state.detailsForm?.updateWhere(
                    ListItemsModifier(
                        predicate = { it.id == id },
                        transform = { it.copy(value = value, error = null) },
                    ),
                ),
                inputLicensePlateSelected = state.inputLicensePlateSelected?.copy(
                    id = id,
                    value = value,
                    error = null,
                ),
            )
        }
    }

    private fun loadPasses(isRefresh: Boolean = false) {
        updateState { state ->
            state.copy(
                inProgress = !isRefresh,
                isRefreshing = isRefresh,
            )
        }

        // We need to ensure we stop collecting the flow if it already has a consumer.
        stopObservingData()
        observeDataJob = launchScope {
            combine(
                flow = parkRepository.observeSelectedPark(),
                flow2 = passRepository.observeFolios(refreshData = true),
                flow3 = gamingRepository.observeReservations(),
                flow4 = gamingReservationHandler.selectedReservationId,
            ) { park, folios, reservations, reservationId ->
                onFoliosRetrieved(park, folios, reservations, reservationId)
                if (reservationId != null) {
                    // Clear the selected reservation ID so that we only emit that once. The
                    // screen should only scroll to the selected reservation on first load
                    gamingReservationHandler.postSelectedReservationId(null)
                }
            }.collect()
        }
    }

    private fun onFoliosRetrieved(
        park: Park?,
        folios: List<Folio>,
        gamingReservations: List<GamingReservation>,
        selectedGamingReservationId: Long?,
    ) {
        val allFolios = folios.sortedBy { it.name }.filter { folio ->
            // If the user has a park selected, filter passes valid at that park, otherwise
            // all passes should be displayed
            park?.id?.let { it in folio.parkIds } ?: true && folio.isFolioActive
        }

        unfilteredFolios = allFolios
        unfilteredGamingReservations = gamingReservations

        val addOns = if (allFolios.isEmpty()) {
            emptyList()
        } else {
            if (park != null) {
                generateAddOnsList(park)
            } else {
                emptyList()
            }
        }

        val allFoliosSpeedyFilter = if (!shouldShowSpeedy(park?.id)) {
            allFolios.filterNot { it.passType == PassType.DAY && it.passLevel == PassLevel.SPEEDY }
        } else {
            allFolios
        }

        updateState { state ->
            state.copy(
                inProgress = false,
                isRefreshing = false,
                gamingTickets = gamingReservations.map(uiMapper::mapGamingReservation),
                passes = uiMapper.mapFolios(allFoliosSpeedyFilter, updatedFolioId),
                addOns = uiMapper.mapAddOns(addOns, qmSID, qmUID),
                filters = uiMapper.mapPassFilters(
                    gamingReservations = gamingReservations,
                    folios = allFoliosSpeedyFilter,
                    selectedFilter = ALL,
                ),
                addOnsStoreUrl = addTrackingParams(park?.storeUrl.orEmpty(), qmSID, qmUID),
                selectedReservationId = selectedGamingReservationId,
                chatUrl = park?.chatUrl,
                shouldShowSpeedy = shouldShowSpeedy(park?.id),
                hasAccessSpeedyLogo = park?.hasSpeedyLogoAccess == true,
                speedyEditPlatesUiModel = uiMapper.mapSpeedyEditPlatesModel(
                    park,
                    uiMapper.mapFolios(allFoliosSpeedyFilter, updatedFolioId),
                    qmSID,
                    qmUID,
                ),
            )
        }
    }

    private fun displayRemovePassDialog(folioId: String) {
        val folio = unfilteredFolios.find { it.id.contains(folioId) }
        updateState { state ->
            state.copy(
                dialogState = DialogState.MessageWithActions(
                    title = stringResolver.resolve(StringAssetIdentifiers.PASSBENEFITS_REMOVEPASS_DIALOG_HEADER),
                    message = stringResolver.resolve(
                        StringAssetIdentifiers.PASSBENEFITS_REMOVEPASS_DIALOG_CONTENT,
                        arrayOf(folio?.name ?: "", folio?.mediaNumber ?: ""),
                    ),
                    primaryAction = { removePass(folioId) },
                    secondaryAction = { dismissDialog() },
                ),
            )
        }
    }

    private fun dismissDialog() {
        updateState { state ->
            state.copy(dialogState = DialogState.None)
        }
    }

    private fun removePass(folioId: String) {
        val folio = unfilteredFolios.find { it.id.contains(folioId) }
        launchScope {
            passRepository.updateFolioActivation(false, folioId).onSuccess {
                updateState { state ->
                    state.copy(
                        dialogState = DialogState.Message(
                            message = stringResolver.resolve(
                                StringAssetIdentifiers.PASSBENEFITS_REMOVEPASS_DIALOG_SUCCESS,
                                arrayOf(folio?.name ?: "", folio?.mediaNumber ?: ""),
                            ),
                        ),
                    )
                }
            }
        }
    }

    private fun updateSpeedyLicensePlates(
        redeemableId: String,
        licensePlate: String?,
        licensePlate2: String?,
    ) {
        updateState { state ->
            state.copy(
                inProgress = true,
            )
        }
        validateFormAndContinue(redeemableId, licensePlate, licensePlate2)
    }

    private fun shouldShowSpeedy(parkId: Int?): Boolean {
        /*return when (parkId) {
            7, 5, 45 -> false
            else -> true
        }*/
        return true
    }

    private fun generateAddOnsList(park: Park): List<AddOnUiModel> {
        return buildList {
            if (shouldShowSpeedy(park.id) && !park.speedyDailyStoreUrl.isNullOrBlank() && !park.speedySeasonStoreUrl.isNullOrBlank()) {
                add(
                    AddOnUiModel(
                        type = AddOnTypeUiModel.SPEEDY_PASS,
                        url = park.speedyDailyStoreUrl!!,
                        hasSpeedyMouseAccess = park.hasSpeedyLogoAccess,
                    ),
                )
            }
            if (!park.bookFlashPassUrl.isNullOrBlank()) {
                add(
                    AddOnUiModel(
                        type = FLASH_PASS,
                        url = park.bookFlashPassUrl.orEmpty(),
                        hasSpeedyMouseAccess = false,
                    ),
                )
            }
            add(
                AddOnUiModel(
                    type = DINING_PASS,
                    url = park.diningPurchaseUrl,
                    hasSpeedyMouseAccess = false,
                ),
            )
            if (!shouldShowSpeedy(park.id) || (park.speedyDailyStoreUrl.isNullOrBlank() && park.speedySeasonStoreUrl.isNullOrBlank())) {
                add(
                    AddOnUiModel(
                        type = PARKING_PASS,
                        url = park.parkingPurchaseUrl,
                        hasSpeedyMouseAccess = false,
                    ),
                )
            }
        }
    }

    private fun filterPasses(selectedFilter: PassFilter) {
        val (filteredPasses, filteredReservations) = when (selectedFilter) {
            SEASON -> unfilteredFolios.filter { it.passType == PassType.SEASON } to emptyList()
            EVENT -> emptyList<Folio>() to unfilteredGamingReservations
            DAY -> unfilteredFolios.filter { it.passType == PassType.DAY || it.passType == PassType.DINING } to emptyList()
            else -> unfilteredFolios to unfilteredGamingReservations
        }
        updateState { state ->
            state.copy(
                gamingTickets = filteredReservations.map(uiMapper::mapGamingReservation),
                passes = uiMapper.mapFolios(filteredPasses, updatedFolioId),
                filters = uiMapper.mapPassFilters(
                    gamingReservations = unfilteredGamingReservations,
                    folios = unfilteredFolios,
                    selectedFilter = selectedFilter,
                ),
            )
        }
    }

    private suspend fun onPassUpdated(updatedFolioId: String) {
        this.updatedFolioId = updatedFolioId
        val updatedPasses = currentState.passes.map { pass ->
            pass.copy(showUpdatedPill = pass.folioId == updatedFolioId)
        }
        updateState { state ->
            state.copy(
                passes = updatedPasses,
                snackState = SnackState.Alert(
                    message = stringResolver.resolve(MYPASSES_ALERT_PASSUPDATED),
                ),
            )
        }
        delay(LENGTH_SHORT)
        this.updatedFolioId = null
        updateState { state ->
            state.copy(
                snackState = SnackState.None,
            )
        }
    }

    private fun onAddToWallet(folioId: String) {
        launchScope {
            val folio = unfilteredFolios.first { it.id == folioId }
            val data = deviceWalletService.generateWalletData(folio)
            val error = if (data == null) stringResolver.resolve(MYPASSES_ERROR_ADDWALLET) else null
            updateState { state ->
                state.copy(
                    deviceWalletItem = data,
                    error = error,
                )
            }
            delay(ADD_TO_WALLET_RESET)
            updateState { state ->
                state.copy(
                    deviceWalletItem = null,
                    error = null,
                )
            }
        }
    }

    private fun stopObservingData() {
        if (observeDataJob != null) {
            observeDataJob?.cancel()
            observeDataJob = null
        }
    }

    private fun getSessionData() {
        qmSID = settingsDao.quantumMetricSID ?: ""
        qmUID = settingsDao.quantumMetricUID ?: ""
    }
}

private const val ADD_TO_WALLET_RESET = 1_000L // 1 second
