package com.sixflags.android.passes.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SimpleRowItemCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.toolbar.CollapsedToolbarState
import com.sixflags.android.core.ui.components.toolbar.SixflagsCollapsedToolbar
import com.sixflags.android.core.ui.components.toolbar.rememberCollapsedToolbarState
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_70
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.AddPassFailWidget
import com.sixflags.kmp.passes.presentation.orders.OrdersViewModel
import com.sixflags.kmp.passes.presentation.orders.model.OrderUiModel
import com.sixflags.kmp.passes.presentation.orders.model.OrdersState
import com.sixflags.kmp.utils.UiTags.Common.CLOSE_BUTTON
import com.sixflags.kmp.utils.UiTags.UploadPass.PASS_ITEM

@Composable
fun OrdersScreen(
    viewModel: OrdersViewModel,
    navigateToOrderDetails: (orderNumber: String) -> Unit,
    navigateToPurchasePass: () -> Unit,
    navigateBack: () -> Unit,
    exitPassLookup: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)

    OrdersScreenContent(
        state = state,
        navigateToOrderDetails = { orderNumber -> navigateToOrderDetails(orderNumber) },
        navigateToPurchasePass = navigateToPurchasePass,
        navigateBack = navigateBack,
        exitPassLookup = exitPassLookup,
    )
}

@Composable
private fun OrdersScreenContent(
    state: OrdersState,
    navigateToOrderDetails: (orderNumber: String) -> Unit,
    navigateToPurchasePass: () -> Unit,
    navigateBack: () -> Unit,
    exitPassLookup: () -> Unit,
) {
    val listState = rememberLazyListState()
    val toolbarState = rememberCollapsedToolbarState(listState = listState)

    Screen(
        backgroundColor = White,
        isLoading = state.inProgress,
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
        ) {
            OrdersListToolbar(
                toolbarState = toolbarState,
                exitPassLookup = exitPassLookup,
            )
            if (state.orders.isEmpty() && !state.inProgress) {
                AddPassFailWidget(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(
                            start = PaddingScreen,
                            end = PaddingScreen,
                            bottom = NavigationBarHeight + SpacingNormal,
                        ),
                    title = stringResource(id = R.string.General_Error),
                    caption = stringResource(id = R.string.LookUpPass_NoOrders_Message),
                    onPurchasePassClicked = navigateToPurchasePass,
                    onTryAgainClicked = navigateBack,
                )
            } else {
                OrdersList(
                    listState = listState,
                    orders = state.orders.toImmutableList(),
                    onOrderClicked = navigateToOrderDetails,
                )
            }
        }
    }
}

@Composable
private fun OrdersListToolbar(
    toolbarState: CollapsedToolbarState,
    exitPassLookup: () -> Unit,
) {
    SixflagsCollapsedToolbar(
        actionsContent = {
            RoundedIconButton(
                modifier = Modifier.tag(CLOSE_BUTTON),
                iconRes = R.drawable.ic_close,
                backgroundColor = White,
                iconTint = ColorPrimary,
                onClick = exitPassLookup,
            )
        },
        backgroundColor = White,
        isCollapsed = toolbarState.isCollapsed,
        titleContent = {
            SixflagsText.Body(text = stringResource(id = R.string.LookUpPass_NavHeader_Title))
        },
    )
}

@Composable
private fun OrdersList(
    listState: LazyListState,
    orders: ImmutableList<OrderUiModel>,
    onOrderClicked: (String) -> Unit,
) {
    LazyColumn(
        state = listState,
        verticalArrangement = Arrangement.spacedBy(SpacingXXXSmall),
        contentPadding = PaddingValues(
            top = SpacingXXXSmall,
            bottom = NavigationBarHeight + SpacingXXXSmall,
            start = PaddingScreen,
            end = PaddingScreen,
        ),
    ) {
        item {
            OrdersScreenHeader()
        }

        items(orders) { order ->
            SimpleRowItemCard(
                modifier = Modifier.tag(PASS_ITEM),
                titleText = order.date,
                descriptionText = order.number,
                descriptionTwoText = "",
                onClick = { onOrderClicked(order.number) },
                startContent = {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pass),
                        contentDescription = null,
                    )
                },
                endContent = {
                    Icon(
                        painter = painterResource(id = R.drawable.ic_carret_right),
                        contentDescription = null,
                        tint = PrimaryNavyBlue,
                    )
                },
                isRedeemable = false,
                redeemableText = "",
            )
        }
    }
}

@Composable
private fun OrdersScreenHeader() {
    Column {
        SixflagsText.Body(
            text = stringResource(id = R.string.LookUpPass_NavHeader_Caption),
            textColor = PrimaryNavyBlue.copy(alpha = ALPHA_70),
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.H4(
            text = stringResource(id = R.string.LookUpPass_NavHeader_Title),
            textColor = PrimaryNavyBlue,
        )
        VerticalSpacer(size = SpacingXXXLarge)
    }
}
