package com.sixflags.kmp.passes.presentation.buypass.list

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.PassProduct
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.passes.presentation.buypass.BuyPassUiMapper
import com.sixflags.kmp.passes.presentation.buypass.PassProductsHandler
import com.sixflags.kmp.passes.presentation.buypass.list.model.BuyPassAction
import com.sixflags.kmp.passes.presentation.buypass.list.model.BuyPassAction.Retry
import com.sixflags.kmp.passes.presentation.buypass.list.model.BuyPassState
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class BuyPassViewModel internal constructor(
    private val args: Args,
    private val parkRepository: ParkRepository,
    private val passRepository: PassRepository,
    private val errorHandler: ErrorHandler,
    private val uiMapper: BuyPassUiMapper,
    private val passProductsHandler: PassProductsHandler,
    private val settingsDao: SettingsDao,
) : SalientViewModel<BuyPassState, BuyPassAction>() {
    /**
     * Setting this as a nullable property to allow this view model to be instantiated from two
     * different flows:
     * 1. From Park Home, where a selected park has been set in the [ParkRepository]
     * 2. From Away From Park, where a selected park has _not_ been set in the [ParkRepository]
     */
    data class Args(
        val parkId: Int?,
    )

    private var qmSID: String = ""
    private var qmUID: String = ""

    init {
        getSessionData()
        loadPasses(args)
    }

    override fun initialState(): BuyPassState = BuyPassState.initState()

    override fun onViewAction(action: BuyPassAction) {
        return when (action) {
            is Retry -> loadPasses(args)
        }
    }

    private fun loadPasses(args: Args) {
        updateState { state ->
            state.copy(
                inProgress = true,
                error = null,
            )
        }
        launchScope {
            // If we have provided a parkId arg, then retrieve that park, otherwise rely on having a
            // selected park set in the repository. Either one of these flows should always return
            // a result.
            args.parkId?.let { parkRepository.getParkById(it).result }
                ?.run { onParkRetrieved(this) } ?: parkRepository.observeSelectedPark()
                .filterNotNull().collect { park ->
                    onParkRetrieved(park)
                }
        }
    }

    private suspend fun onParkRetrieved(park: Park) {
        passRepository.getAvailablePassProducts(park = park)
            .onSuccess { products -> onPassesRetrieved(park, products) }.onError(::handleError)
    }

    private suspend fun onPassesRetrieved(
        park: Park,
        passProducts: List<PassProduct>,
    ) {
        passProductsHandler.postProductList(passProducts)
        updateState { state ->
            state.copy(
                inProgress = false,
                parkName = park.name.uppercase(),
                passes = uiMapper.mapProducts(
                    passProducts = passProducts,
                    qmSID = qmSID,
                    qmUID = qmUID,
                    isBenefitsScreen = false,
                    parkId = park.id,
                ),
                memberships = uiMapper.mapMembershipProducts(
                    parkId = park.id,
                    passProducts = passProducts,
                    qmSID = qmSID,
                    qmUID = qmUID,
                ),
            )
        }
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                error = errorHandler.getErrorMessage(error),
            )
        }
    }

    private fun getSessionData() {
        qmSID = settingsDao.quantumMetricSID ?: ""
        qmUID = settingsDao.quantumMetricUID ?: ""
    }
}
