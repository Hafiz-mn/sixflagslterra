package com.sixflags.kmp.passes.presentation.orders

import com.sixflags.kmp.core.api.domain.onError
import com.sixflags.kmp.core.api.domain.onSuccess
import com.sixflags.kmp.core.domain.RepositoryError
import com.sixflags.kmp.core.domain.pass.PassRepository
import com.sixflags.kmp.core.domain.pass.model.EComOrder
import com.sixflags.kmp.core.ui.core.ImmutableModel
import com.sixflags.kmp.core.ui.presentation.core.SalientViewModel
import com.sixflags.kmp.core.utils.ErrorHandler
import com.sixflags.kmp.passes.presentation.orders.model.OrdersAction
import com.sixflags.kmp.passes.presentation.orders.model.OrdersState

@ImmutableModel
class OrdersViewModel internal constructor(
    private val args: Args,
    private val passRepository: PassRepository,
    private val errorHandler: ErrorHandler,
    private val uiMapper: OrdersUiMapper,
) : SalientViewModel<OrdersState, OrdersAction>() {

    data class Args(
        val email: String,
        val phone: String,
    )

    init {
        loadData()
    }

    override fun initialState(): OrdersState = OrdersState.initState()

    override fun onViewAction(action: OrdersAction) {
        when (action) {
            else -> loadData()
        }
    }

    private fun loadData() {
        updateState { state ->
            state.copy(
                inProgress = true,
                errorMessage = null,
            )
        }

        launchScope {
            passRepository.getAllOrders(args.email, args.phone).onSuccess { orders ->
                onOrdersRetrieved(orders)
            }.onError(::handleError)
        }
    }

    private fun onOrdersRetrieved(eComOrders: List<EComOrder>) {
        updateState { state ->
            state.copy(
                orders = eComOrders.map(uiMapper::mapOrder),
                inProgress = false,
            )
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
}
