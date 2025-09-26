package com.sixflags.kmp.passes.presentation.passbenefits

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.CouponPreview
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers
import com.sixflags.kmp.core.ui.assets.StringAssetIdentifiers.MYPASSES_ERROR_ADDWALLET
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState
import com.sixflags.kmp.core.ui.service.DeviceWalletService
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.core.utils.StringResolver
import com.sixflags.kmp.passes.presentation.PassesUiMapper
import com.sixflags.kmp.passes.presentation.model.DropDownUiModel
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitsAction
import com.sixflags.kmp.passes.presentation.passbenefits.model.PassBenefitsState
import kotlinx.coroutines.delay

@ImmutableModel
class PassBenefitsViewModel internal constructor(
    private val args: Args,
    private val parkRepository: ParkRepository,
    private val passRepository: PassRepository,
    private val errorHandler: ErrorHandler,
    private val uiMapper: PassesUiMapper,
    private val deviceWalletService: DeviceWalletService,
    private val stringResolver: StringResolver,
    private val analyticsHandler: AnalyticsHandler,
    private val settingsDao: SettingsDao,
) : SalientViewModel<PassBenefitsState, PassBenefitsAction>() {
    private var qmSID: String = ""
    private var qmUID: String = ""

    data class Args(
        val folioId: String,
    )

    private lateinit var folio: Folio

    init {
        getSessionData()
        loadPass(args.folioId)
    }

    override fun initialState(): PassBenefitsState = PassBenefitsState.initState()

    override fun onViewAction(action: PassBenefitsAction) {
        when (action) {
            is PassBenefitsAction.AddToWallet -> onAddToWallet()
            is PassBenefitsAction.DisplayRemovePassDialog -> displayRemovePassDialog(action.folioId)
            is PassBenefitsAction.OnRemovePass -> removePass(action.folioId)
            is PassBenefitsAction.ParkSelected -> refreshCouponsWithParkSelected(action.parkId)
        }
    }

    private fun loadPass(folioId: String) {
        updateState { state ->
            state.copy(
                inProgress = true,
                couponsInProgress = true,
            )
        }
        launchScope {
            passRepository.getFolioById(folioId).onSuccess { pass -> onPassRetrieved(pass) }
                .onError(::handleError)
        }
    }

    private fun getParkSelected() {
        launchScope {
            val parkHome = getParkById()
            parkRepository.getSelectedPark().onSuccess { park ->
                updateState { state ->
                    state.copy(
                        parkSelected = DropDownUiModel(
                            id = park.id,
                            value = park.name,
                        ),
                    )
                }
            }.onError {
                updateState { state ->
                    state.copy(
                        parkSelected = DropDownUiModel(
                            id = folio.homeParkId,
                            value = parkHome.name,
                        ),
                    )
                }
            }
        }
    }

    private fun refreshCouponsWithParkSelected(parkId: Int) {
        val types =
            state.value.couponsPreview
                .filter { it.validAt.contains(parkId) }
                .map { it.type }
                .sortedBy { it.name }
                .toSet()

        updateState { state ->
            state.copy(
                inProgress = false,
                coupons = uiMapper.mapCouponCategories(types),
                dropDownParkSelected = if (parkId > 0) parkId else folio.homeParkId,
            )
        }
    }

    private suspend fun loadParksInfo(coupons: List<CouponPreview>) {
        val parkIds = mutableListOf<Int>()
        coupons.map {
            it.validAt.forEach { parkId ->
                if (!parkIds.contains(parkId)) {
                    parkIds.add(parkId)
                }
            }
        }
        val listParks = if (parkIds.isNotEmpty()) {
            parkRepository.getParksByIds(parkIds).result.orEmpty()
        } else {
            emptyList()
        }
        updateState { state ->
            state.copy(
                listParks = listParks.map {
                    DropDownUiModel(
                        value = it.name,
                        id = it.id,
                    )
                },
            )
        }
    }

    private fun displayRemovePassDialog(folioId: String) {
        updateState { state ->
            state.copy(
                dialogState = DialogState.MessageWithActions(
                    title = stringResolver.resolve(StringAssetIdentifiers.PASSBENEFITS_REMOVEPASS_DIALOG_HEADER),
                    message = stringResolver.resolve(
                        StringAssetIdentifiers.PASSBENEFITS_REMOVEPASS_DIALOG_CONTENT,
                        arrayOf(folio.name, folio.mediaNumber),
                    ),
                    primaryAction = { removePass(folioId) },
                    secondaryAction = { dismissDialog() },
                ),
            )
        }
    }

    private fun removePass(folioId: String) {
        launchScope {
            passRepository.updateFolioActivation(false, folioId).onSuccess {
                fetchFolios()
                updateState { state ->
                    state.copy(
                        dialogState = DialogState.Message(
                            message = stringResolver.resolve(
                                StringAssetIdentifiers.PASSBENEFITS_REMOVEPASS_DIALOG_SUCCESS,
                                arrayOf(folio.name, folio.mediaNumber),
                            ),
                        ),
                    )
                }
            }.onError(::handleError)
        }
    }

    private fun fetchFolios() {
        launchScope {
            passRepository.observeFolios().collect { folios ->
                updateState { state ->
                    state.copy(
                        shouldNavigateHomeScreen = folios.none { it.isFolioActive },
                    )
                }
            }
        }
    }

    private fun dismissDialog() {
        updateState { state ->
            state.copy(dialogState = DialogState.None)
        }
    }

    private suspend fun getParkById(): Park {
        return parkRepository.getParkById(folio.homeParkId).result!!
    }

    private suspend fun onPassRetrieved(folio: Folio) {
        this.folio = folio
        val park = parkRepository.getParkById(folio.homeParkId).result!!
        val selectedPark: Int = parkRepository.getSelectedPark().result?.id ?: -1
        updateState {
            uiMapper.mapPassBenefitsUiModel(park, selectedPark, folio, qmSID, qmUID)
        }
        analyticsHandler.logEvent(
            PassesEvents.PassBenefitsViewed(
                parkId = park.id.toString(),
                parkName = park.name,
                passType = folio.passLevel.toString(),
            ),
        )
        getParkSelected()
        passRepository.getCoupons(folio.id, mediaNumber = folio.mediaNumber).onSuccess {
            onCouponsRetrieved(it)
            loadParksInfo(it)
        }.onError { onCouponsRetrieved(emptyList()) }
    }

    private fun onCouponsRetrieved(couponPreviews: List<CouponPreview>) {
        val parkSelected =
            if (state.value.parkSelected.id > 0) state.value.parkSelected.id else folio.homeParkId
        val types = couponPreviews.filter { it.validAt.contains(parkSelected) }.map { it.type }
            .sortedBy { it.name }.toSet()
        updateState { state ->
            state.copy(
                coupons = uiMapper.mapCouponCategories(types),
                couponsInProgress = false,
                couponsPreview = couponPreviews,
                dropDownParkSelected = parkSelected,
            )
        }
    }

    private fun onAddToWallet() {
        launchScope {
            val data = deviceWalletService.generateWalletData(folio)
            val error = if (data == null) stringResolver.resolve(MYPASSES_ERROR_ADDWALLET) else null
            updateState { state ->
                state.copy(
                    deviceWalletItem = data,
                    errorMessage = error,
                )
            }
            delay(ADD_TO_WALLET_RESET)
            updateState { state ->
                state.copy(
                    deviceWalletItem = null,
                    errorMessage = null,
                )
            }
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
    }

    override fun onCleared() {
        super.onCleared()
        passRepository.clearCoupons()
    }

    private fun getSessionData() {
        qmSID = settingsDao.quantumMetricSID ?: ""
        qmUID = settingsDao.quantumMetricUID ?: ""
    }
}

private const val ADD_TO_WALLET_RESET = 1_000L // 1 second
