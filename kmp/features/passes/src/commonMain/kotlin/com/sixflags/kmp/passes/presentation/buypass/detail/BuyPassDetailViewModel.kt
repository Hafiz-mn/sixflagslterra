package com.sixflags.kmp.passes.presentation.buypass.detail

import com.sixflags.kmp.core.data.local.SettingsDao
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.park.model.Park
import com.sixflags.kmp.core.domain.pass.model.PassProduct
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.BuyPassCheckout
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.passes.presentation.buypass.BuyPassUiMapper
import com.sixflags.kmp.passes.presentation.buypass.PassProductsHandler
import com.sixflags.kmp.passes.presentation.buypass.detail.model.BuyPassDetailAction
import com.sixflags.kmp.passes.presentation.buypass.detail.model.BuyPassDetailState
import kotlinx.coroutines.flow.filterNotNull

@ImmutableModel
class BuyPassDetailViewModel internal constructor(
    private val args: Args,
    private val parkRepository: ParkRepository,
    private val passProductsHandler: PassProductsHandler,
    private val uiMapper: BuyPassUiMapper,
    private val analyticsHandler: AnalyticsHandler,
    private val settingsDao: SettingsDao,
) : SalientViewModel<BuyPassDetailState, BuyPassDetailAction>() {
    /**
     * Setting the [parkId] as a nullable property to allow this view model to be instantiated
     * from two different flows:
     * 1. From Park Home, where a selected park has been set in the [ParkRepository]
     * 2. From Away From Park, where a selected park has _not_ been set in the [ParkRepository]
     */
    data class Args(
        val parkId: Int?,
        val selectedProductId: String,
    )

    private var selectedPark: Park? = null
    private var qmSID: String = ""
    private var qmUID: String = ""

    init {
        getSessionData()
        loadData(args)
    }

    override fun initialState(): BuyPassDetailState = BuyPassDetailState.initState()

    override fun onViewAction(action: BuyPassDetailAction) {}

    fun sendBuyPassAnalyticsEvent(passId: String) {
        val passType =
            passProductsHandler.productList.value.firstOrNull { it.id == passId }?.passLevel?.toString()
        val event = BuyPassCheckout(
            parkId = selectedPark!!.id.toString(),
            parkName = selectedPark!!.name,
            passType = passType ?: passId,
        )
        analyticsHandler.logEvent(event)
    }

    private fun loadData(args: Args) {
        launchScope {
            args.parkId?.let { parkRepository.getParkById(it).result }?.run {
                onParkRetrieved(args, this)
            } ?: parkRepository.observeSelectedPark().filterNotNull().collect { park ->
                onParkRetrieved(args, park)
            }
        }
    }

    private suspend fun onParkRetrieved(
        args: Args,
        park: Park,
    ) {
        this.selectedPark = park

        passProductsHandler.productList.collect { products ->
            onProductsRetrieved(
                park = park,
                products = products,
                selectedProductId = args.selectedProductId,
            )
        }
    }

    private fun onProductsRetrieved(
        park: Park,
        products: List<PassProduct>,
        selectedProductId: String,
    ) {
        val filteredList: List<PassProduct> = uiMapper.filterMembershipOrPasses(products, selectedProductId)
        val selectedIndex: Int = filteredList.indexOfFirst { it.id == selectedProductId }
        updateState { state ->
            state.copy(
                passes = uiMapper.mapProducts(
                    parkId = park.id,
                    passProducts = filteredList,
                    qmSID = qmSID,
                    qmUID = qmUID,
                    isBenefitsScreen = true,
                ),
                initIndex = selectedIndex,
                groupPassOptions = uiMapper.createGroupPassOptions(
                    groupPassPurchaseUrl = park.groupPassPurchaseUrl,
                    groupPassInquiryUrl = park.groupPassInquiryUrl,
                    qmSID = qmSID,
                    qmUID = qmUID,
                ),
            )
        }
    }

    private fun getSessionData() {
        qmSID = settingsDao.quantumMetricSID ?: ""
        qmUID = settingsDao.quantumMetricUID ?: ""
    }
}

const val GROUP_PASS_ID = "groupPass"
