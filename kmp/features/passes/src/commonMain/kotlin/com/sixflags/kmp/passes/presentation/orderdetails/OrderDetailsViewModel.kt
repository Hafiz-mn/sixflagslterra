package com.sixflags.kmp.passes.presentation.orderdetails

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.model.Folio
import com.sixflags.kmp.core.domain.park.ParkRepository
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.OrderDetails
import com.sixflags.kmp.core.ui.analytics.AnalyticsHandler
import com.sixflags.kmp.core.ui.analytics.events.PassesEvents.UploadPassCompleted
import com.sixflags.kmp.core.ui.analytics.events.PassesKeys.INPUT_METHOD_LOOKUP
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.DateTimeUtils.DISPLAY_LONG_DATE
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.AddAllOrderItems
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.AddOrderItem
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.Retry
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsState

@ImmutableModel
class OrderDetailsViewModel internal constructor(
    private val args: Args,
    private val passRepository: PassRepository,
    private val errorHandler: ErrorHandler,
    private val parkRepository: ParkRepository,
    private val uiMapper: OrderDetailsUiMapper,
    private val analyticsHandler: AnalyticsHandler,
) : SalientViewModel<OrderDetailsState, OrderDetailsAction>() {

    data class Args(
        val orderNumber: String,
    )

    private var folios = mutableListOf<Folio>()

    init {
        loadData(args.orderNumber)
    }

    override fun initialState(): OrderDetailsState = OrderDetailsState.initState()

    override fun onViewAction(action: OrderDetailsAction) {
        when (action) {
            AddAllOrderItems -> addAllOrders()
            is AddOrderItem -> addOrder(folioId = action.id)
            is Retry -> loadData(args.orderNumber)
        }
    }

    private fun loadData(orderNumber: String) {
        updateState { state ->
            state.copy(
                inProgress = true,
                errorMessage = null,
            )
        }

        launchScope {
            passRepository.getOrderItems(orderNumber).onSuccess { orderDetails ->
                observeExistingFolios(orderDetails)
            }.onError(::handleError)
        }
    }

    private suspend fun observeExistingFolios(orderDetails: OrderDetails) {
        passRepository.observeFolios().collect { folios ->
            onDataRetrieved(folios, orderDetails)
        }
    }

    private suspend fun onDataRetrieved(
        existingFolios: List<Folio>,
        orderDetails: OrderDetails,
    ) {
        folios.clear()
        folios.addAll(orderDetails.folios)
        val uiModels = orderDetails.folios.map { item ->
            val validParkName = getParkNameForId(item.homeParkId)
            val isAlreadyAdded = existingFolios.filter { it.isFolioActive }.any { folio -> folio.id == item.id }

            uiMapper.mapOrderItem(
                item = item,
                validParkName = validParkName,
                isAlreadyAdded = isAlreadyAdded,
            )
        }

        updateState { state ->
            state.copy(
                inProgress = false,
                orderNumber = orderDetails.orderNumber,
                orderDateText = orderDetails.orderDate.format(DISPLAY_LONG_DATE),
                orderItems = uiModels,
                shouldEnableAddAllCta = !uiModels.all { it.isAlreadyAdded },
            )
        }
    }

    private suspend fun getParkNameForId(parkId: Int): String {
        return parkRepository.getParkById(parkId).result?.name.orEmpty()
    }

    private fun handleError(error: RepositoryError) {
        updateState { state ->
            state.copy(
                inProgress = false,
                errorMessage = errorHandler.getErrorMessage(error),
            )
        }
        analyticsHandler.logEvent(
            UploadPassCompleted(
                inputMethod = INPUT_METHOD_LOOKUP,
                isSuccessful = false,
            ),
        )
    }

    private fun addAllOrders() {
        launchScope {
            passRepository.addFolios(folios)
        }
        analyticsHandler.logEvent(
            UploadPassCompleted(
                inputMethod = INPUT_METHOD_LOOKUP,
                isSuccessful = true,
            ),
        )
    }

    private fun addOrder(folioId: String) {
        val pass = folios.first { it.id == folioId }
        launchScope {
            passRepository.addFolio(pass)
        }
        analyticsHandler.logEvent(
            UploadPassCompleted(
                inputMethod = INPUT_METHOD_LOOKUP,
                isSuccessful = true,
            ),
        )
    }
}
