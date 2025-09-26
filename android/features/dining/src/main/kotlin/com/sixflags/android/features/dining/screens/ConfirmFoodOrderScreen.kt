package com.sixflags.android.features.dining.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.NavigationButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.dining.R
import com.sixflags.android.features.dining.components.BagLineItemWidget
import com.sixflags.android.features.dining.components.BagScreenHeader
import com.sixflags.android.features.dining.components.OrderReadyWidget
import com.sixflags.android.features.dining.components.OrderTotalWidget
import com.sixflags.android.features.dining.components.rememberShowToolbarState
import com.sixflags.android.features.dining.utils.FoodOrderPaymentEffect
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState.Failed
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState.None
import com.sixflags.kmp.dining.presentation.bag.model.OrderCompleteState.Success
import com.sixflags.kmp.dining.presentation.confirmation.ConfirmFoodOrderViewModel
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.CancelPayment
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.CompleteOrder
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.PaymentFailed
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.ReloadTotals
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderAction.StartPayment
import com.sixflags.kmp.dining.presentation.confirmation.model.ConfirmFoodOrderState

@Composable
fun ConfirmFoodOrderScreen(
    viewModel: ConfirmFoodOrderViewModel,
    navigateToOrderResult: (orderId: String?) -> Unit,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    FoodOrderPaymentEffect(
        paymentState = state.paymentState,
        onSuccess = { nonce, payType -> viewModel.onViewAction(CompleteOrder(nonce, payType)) },
        onFailed = { cause -> viewModel.onViewAction(PaymentFailed(cause)) },
        onCancelled = { viewModel.onViewAction(CancelPayment) },
    )
    LaunchedEffect(state.orderState) {
        when (val orderState = state.orderState) {
            is Success -> navigateToOrderResult(orderState.orderId)
            Failed -> navigateToOrderResult(null)
            None -> {} // Do Nothing.
        }
    }
    ConfirmFoodOrderScreenContent(
        state = state,
        reloadTotals = { viewModel.onViewAction(ReloadTotals) },
        placeOrder = { viewModel.onViewAction(StartPayment) },
        navigateBack = navigateBack,
    )
}

@Composable
private fun ConfirmFoodOrderScreenContent(
    state: ConfirmFoodOrderState,
    reloadTotals: () -> Unit,
    navigateBack: () -> Unit,
    placeOrder: () -> Unit,
) {
    val listState = rememberLazyListState()

    Screen(
        backgroundColor = White,
    ) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = SpacingLarge,
                end = SpacingLarge,
                top = StatusBarHeight + ToolbarHeightCollapsed + SpacingLarge,
                bottom = NavigationBarHeight + SpacingLarge,
            ),
            state = listState,
        ) {
            item {
                BagScreenHeader(
                    restaurantName = state.restaurantName,
                    title = stringResource(id = R.string.ConfirmFoodOrder_Content_Title),
                )
            }
            items(state.bagItems) { item ->
                BagLineItemWidget(
                    item = item,
                )
            }
            item { OrderReadyWidget() }
            item { OrderTotalWidget(orderTotalUiModel = state.orderTotals, reload = reloadTotals) }
            item {
                VerticalSpacer(size = SpacingXXLarge)
                SixflagsButton.Primary(
                    modifier = Modifier.fillMaxWidth(),
                    text = stringResource(id = R.string.ConfirmFoodOrder_Action_Payment),
                    onClick = placeOrder,
                    isLoading = state.inProgress,
                )
            }
        }

        val invertBackButton by rememberShowToolbarState(listState = listState)
        NavigationButton(
            modifier = Modifier.padding(start = SpacingLarge, top = StatusBarHeight + SpacingLarge),
            navigateBack = navigateBack,
            invertBackButton = invertBackButton,
        )
    }
}
