package com.sixflags.android.features.dining.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.NavigationButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.CHECKOUT_TOOLBAR_VISIBILITY_OFFSET
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.features.dining.components.BagLineItemWidget
import com.sixflags.android.features.dining.components.BagScreenHeader
import com.sixflags.android.features.dining.components.MenuItemQuantityWidget
import com.sixflags.android.features.dining.components.OrderReadyWidget
import com.sixflags.android.features.dining.components.OrderTotalWidget
import com.sixflags.kmp.dining.presentation.bag.BagViewModel
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.CancelRemoveItem
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.ConfirmRemoveItem
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.DecreaseItemQuantity
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.IncreaseItemQuantity
import com.sixflags.kmp.dining.presentation.bag.model.BagAction.ReloadTotals
import com.sixflags.kmp.dining.presentation.bag.model.BagItemUiModel
import com.sixflags.kmp.dining.presentation.bag.model.BagState
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel
import com.sixflags.kmp.utils.UiTags.Checkout.CANCEL_REMOVE_ITEM
import com.sixflags.kmp.utils.UiTags.Checkout.DINING_PASS_CTA
import com.sixflags.kmp.utils.UiTags.Checkout.EDIT_CART
import com.sixflags.kmp.utils.UiTags.Checkout.PAYMENT_CTA
import com.sixflags.kmp.utils.UiTags.Checkout.REMOVE_ITEM

@Composable
fun BagScreen(
    viewModel: BagViewModel,
    navigateToConfirmOrder: () -> Unit,
    navigateBack: () -> Unit,
    editBagItem: (itemId: String, bagLineId: String) -> Unit,
    applyAllSeasonDining: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    LaunchedEffect(state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            navigateBack()
        }
    }
    BagScreenContent(
        bagState = state,
        orderTotalUiModel = state.orderTotals,
        navigateBack = navigateBack,
        increaseQuantity = { viewModel.onViewAction(IncreaseItemQuantity(it)) },
        decreaseQuantity = { viewModel.onViewAction(DecreaseItemQuantity(it)) },
        navigateToConfirm = navigateToConfirmOrder,
        confirmRemoveItem = { viewModel.onViewAction(ConfirmRemoveItem) },
        cancelRemoveItem = { viewModel.onViewAction(CancelRemoveItem) },
        editBagItem = editBagItem,
        reloadTotals = { viewModel.onViewAction(ReloadTotals) },
        applyAllSeasonDining = applyAllSeasonDining,
    )
}

@Suppress("LongMethod")
@Composable
private fun BagScreenContent(
    bagState: BagState,
    orderTotalUiModel: OrderTotalUiModel,
    increaseQuantity: (String) -> Unit,
    decreaseQuantity: (String) -> Unit,
    navigateToConfirm: () -> Unit,
    navigateBack: () -> Unit,
    confirmRemoveItem: () -> Unit,
    cancelRemoveItem: () -> Unit,
    reloadTotals: () -> Unit,
    editBagItem: (itemId: String, bagLineId: String) -> Unit,
    applyAllSeasonDining: () -> Unit,
) {
    val listState = rememberLazyListState()

    Screen(
        backgroundColor = Color.White,
    ) {
        LazyColumn(
            contentPadding =
            PaddingValues(
                start = SpacingLarge,
                end = SpacingLarge,
                top = StatusBarHeight + ToolbarHeightCollapsed + SpacingLarge,
                bottom = NavigationBarHeight + SpacingLarge,
            ),
            state = listState,
        ) {
            item {
                BagScreenHeader(
                    restaurantName = bagState.restaurantName,
                    title = stringResource(id = R.string.Checkout_YourBag_Label),
                )
            }
            bagItems(
                bagItems = bagState.bagItems,
                increaseQuantity = increaseQuantity,
                decreaseQuantity = decreaseQuantity,
                editBagItem = editBagItem,
            )
            item { OrderReadyWidget() }
            item { OrderTotalWidget(orderTotalUiModel = orderTotalUiModel, reload = reloadTotals) }
            item {
                BagActions(
                    enableCTAs = bagState.enableCTAs,
                    enableDiningPassCta = bagState.enableDiningPassCTA,
                    showPaymentCta = bagState.displayCheckoutCTA,
                    applyAllSeasonDining = applyAllSeasonDining,
                    navigateToConfirm = navigateToConfirm,
                    hasAddedCredits = bagState.hasAddedCredits,
                )
            }
        }

        val invertBackButton by rememberShowToolbarState(listState = listState)
        NavigationButton(
            modifier = Modifier.padding(start = SpacingLarge, top = StatusBarHeight + SpacingLarge),
            navigateBack = navigateBack,
            invertBackButton = invertBackButton,
        )

        if (bagState.showConfirmRemoveDialog) {
            AlertDialog(
                title = { SixflagsText.H5(text = stringResource(id = R.string.Bag_RemoveAlert_Title)) },
                primaryAction = {
                    SixflagsButton.Primary(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .tag(REMOVE_ITEM),
                        text = stringResource(id = R.string.Bag_RemoveAlert_Action),
                        onClick = confirmRemoveItem,
                    )
                },
                secondaryAction = {
                    SixflagsButton.Secondary(
                        modifier =
                        Modifier
                            .fillMaxWidth()
                            .tag(CANCEL_REMOVE_ITEM),
                        text = stringResource(id = R.string.Action_Cancel),
                        onClick = cancelRemoveItem,
                    )
                },
                onDismissed = cancelRemoveItem,
            )
        }
    }
}

@Composable
private fun rememberShowToolbarState(listState: LazyListState): State<Boolean> {
    return remember {
        derivedStateOf {
            (
                listState.firstVisibleItemIndex == 0 &&
                    listState.firstVisibleItemScrollOffset
                    > CHECKOUT_TOOLBAR_VISIBILITY_OFFSET
                ) ||
                listState.firstVisibleItemIndex > 0
        }
    }
}

fun LazyListScope.bagItems(
    bagItems: List<BagItemUiModel>,
    increaseQuantity: (String) -> Unit,
    decreaseQuantity: (String) -> Unit,
    editBagItem: (itemId: String, bagLineId: String) -> Unit,
) {
    items(bagItems) { item ->
        BagLineItemWidget(
            item = item,
            footerContent = {
                BagLineItemActionsRow(
                    item = item,
                    increaseQuantity = increaseQuantity,
                    decreaseQuantity = decreaseQuantity,
                    editBagItem = { editBagItem(item.itemId, item.lineId) },
                )
                VerticalSpacer(SpacingLarge)
            },
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun BagLineItemActionsRow(
    item: BagItemUiModel,
    increaseQuantity: (String) -> Unit,
    decreaseQuantity: (String) -> Unit,
    editBagItem: (String) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = SpaceBetween,
    ) {
        MenuItemQuantityWidget(
            modifier = Modifier,
            quantity = item.quantity,
            decreaseQuantity = { decreaseQuantity(item.lineId) },
            increaseQuantity = { increaseQuantity(item.lineId) },
            isForCheckout = true,
        )
        SixflagsText.Body(
            modifier =
            Modifier
                .background(
                    color = TertiaryLight,
                    shape = RoundedCornerShape(SpacingLarge),
                )
                .padding(horizontal = SpacingXXSmall, vertical = SpacingXXXXXSmall)
                .tag(EDIT_CART)
                .clickable(onClick = { editBagItem(item.lineId) }),
            text = stringResource(id = R.string.Checkout_Edit_Label),
            textSize = TextSizeDefault,
        )
    }
}

@Composable
private fun BagActions(
    enableCTAs: Boolean,
    enableDiningPassCta: Boolean,
    showPaymentCta: Boolean,
    applyAllSeasonDining: () -> Unit,
    navigateToConfirm: () -> Unit,
    hasAddedCredits: Boolean,
) {
    Column(
        modifier = Modifier.padding(vertical = SpacingXXLarge),
    ) {
        SixflagsButton.Secondary(
            modifier =
            Modifier
                .fillMaxWidth()
                .tag(DINING_PASS_CTA),
            text =
            if (hasAddedCredits) {
                stringResource(id = R.string.Checkout_ApplyDining_CTA)
            } else {
                stringResource(id = R.string.DiningPass_ApplyDiningPass_Label)
            },
            isEnabled = enableCTAs && enableDiningPassCta,
            onClick = applyAllSeasonDining,
        )
        VerticalSpacer(SpacingXXXSmall)
        if (showPaymentCta) {
            SixflagsButton.Primary(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .tag(PAYMENT_CTA),
                text = stringResource(id = R.string.Checkout_Review_CTA),
                isEnabled = enableCTAs,
                onClick = navigateToConfirm,
            )
        }
    }
}
