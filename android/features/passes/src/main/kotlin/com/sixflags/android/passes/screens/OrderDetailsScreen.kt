package com.sixflags.android.passes.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SimpleRowItemCard
import com.sixflags.android.core.ui.components.SixflagsButton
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
import com.sixflags.android.core.ui.theme.Dimens.BottomNavigationHeight
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.WhiteFadeOutGradientColors
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.AddPassErrorWidget
import com.sixflags.kmp.passes.presentation.orderdetails.OrderDetailsViewModel
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.AddAllOrderItems
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.AddOrderItem
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsAction.Retry
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderDetailsState
import com.sixflags.kmp.passes.presentation.orderdetails.model.OrderItemUiModel
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType.MULTI_PASS
import com.sixflags.kmp.passes.presentation.success.model.SuccessFlowType.SINGLE_PASS
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.CLOSE_BUTTON
import com.sixflags.kmp.utils.UiTags.UploadPass.PASS_DATE
import com.sixflags.kmp.utils.UiTags.UploadPass.PASS_ITEM

@Composable
fun OrderDetailsScreen(
    viewModel: OrderDetailsViewModel,
    navigateToSuccess: (flowType: SuccessFlowType, successTitle: String, homeParkId: Int) -> Unit,
    navigateBack: () -> Unit,
    exitPassLookup: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)

    // Success title to pass to the Success screen if the user is adding all passes
    val passCount = state.orderItems.count()
    val multiPassSuccessTitle = when (passCount > 1) {
        true -> stringResource(id = R.string.LookUpSuccess_MultiPass_PluralTitle, passCount)
        else -> stringResource(id = R.string.LookUpSuccess_MultiPass_SingularTitle, passCount)
    }

    OrderDetailsScreenContent(
        state = state,
        addOrderItem = { item ->
            viewModel.onViewAction(AddOrderItem(id = item.folioId))
            navigateToSuccess(SINGLE_PASS, item.name, item.homeParkId)
        },
        addAllOrderItems = {
            viewModel.onViewAction(AddAllOrderItems)
            // We navigate to success with a generated `passName` value and
            // the `homeParkId` associated with the first order item from the
            // list being added
            navigateToSuccess(
                MULTI_PASS,
                multiPassSuccessTitle,
                state.orderItems.first().homeParkId,
            )
        },
        navigateBack = navigateBack,
        exitPassLookup = exitPassLookup,
        retry = { viewModel.onViewAction(Retry) },
    )
}

@Composable
private fun OrderDetailsScreenContent(
    state: OrderDetailsState,
    addOrderItem: (item: OrderItemUiModel) -> Unit,
    addAllOrderItems: () -> Unit,
    navigateBack: () -> Unit,
    exitPassLookup: () -> Unit,
    retry: () -> Unit,
) {
    val listState = rememberLazyListState()
    val toolbarState = rememberCollapsedToolbarState(listState = listState)
    Screen(
        backgroundColor = White,
        isLoading = state.inProgress,
        errorMessage = state.errorMessage,
        onRetry = retry,
    ) {
        Column {
            OrderDetailsToolbar(
                toolbarState = toolbarState,
                titleText = state.orderDateText,
                exitPassLookup = exitPassLookup,
                navigateBack = navigateBack,
            )
            if (state.errorMessage != null) {
                AddPassErrorWidget(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = BottomNavigationHeight),
                    title = stringResource(id = R.string.General_Error),
                    caption = state.errorMessage.orEmpty(),
                )
            } else {
                OrdersList(
                    listState = listState,
                    orderItems = state.orderItems.toImmutableList(),
                    inProgress = state.inProgress,
                    orderDateText = state.orderDateText,
                    orderNumber = state.orderNumber,
                    addOrderItem = addOrderItem,
                )
            }
        }
        ScreenActions(state = state, addAllOrderItems = addAllOrderItems)
    }
}

@Composable
private fun OrderDetailsToolbar(
    toolbarState: CollapsedToolbarState,
    titleText: String,
    exitPassLookup: () -> Unit,
    navigateBack: () -> Unit,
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
        navigationContent = {
            RoundedIconButton(
                modifier = Modifier.tag(BACK_BUTTON),
                iconRes = R.drawable.ic_back,
                backgroundColor = White,
                iconTint = ColorPrimary,
                onClick = navigateBack,
            )
        },
        backgroundColor = White,
        isCollapsed = toolbarState.isCollapsed,
        titleContent = {
            SixflagsText.Body(text = titleText)
        },
    )
}

@Composable
private fun OrdersList(
    listState: LazyListState,
    orderItems: ImmutableList<OrderItemUiModel>,
    inProgress: Boolean,
    orderDateText: String,
    orderNumber: String,
    addOrderItem: (item: OrderItemUiModel) -> Unit,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            // The height of the bottom CTA container
            bottom = ButtonHeight + BottomNavigationHeight + SpacingXXXLarge,
        ),
    ) {
        item {
            NavHeader(
                orderDate = orderDateText,
                orderNumber = orderNumber,
            )
            VerticalSpacer(SpacingXXXLarge)
        }

        if (orderItems.isEmpty() && !inProgress) {
            item {
                SixflagsText.Body(
                    modifier = Modifier.padding(horizontal = PaddingScreen),
                    text = stringResource(id = R.string.OrderDetails_EmptyState_Message),
                    textAlign = TextAlign.Center,
                )
            }
        }

        itemsIndexed(orderItems) { index, item ->
            SimpleRowItemCard(
                titleText = item.name,
                descriptionText = item.parkName,
                descriptionTwoText = "",
                endContent = {
                    PassAddedLabel(
                        item = item,
                        onClick = { addOrderItem(item) },
                    )
                },
                modifier = Modifier
                    .padding(horizontal = PaddingScreen)
                    .tag(PASS_ITEM),
                isRedeemable = false,
                redeemableText = "",
            )
            if (index != orderItems.lastIndex) {
                VerticalSpacer(SpacingXXXSmall)
            }
        }
    }
}

@Composable
private fun NavHeader(
    orderDate: String,
    orderNumber: String,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = PaddingScreen),
    ) {
        SixflagsText.H4(
            modifier = Modifier.tag(PASS_DATE),
            text = orderDate,
            textColor = PrimaryNavyBlue,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.Body(
            text = orderNumber,
            textColor = PrimaryNavyBlue.copy(alpha = ALPHA_70),
        )
    }
}

@Composable
private fun PassAddedLabel(
    item: OrderItemUiModel,
    onClick: () -> Unit,
) {
    val label = when (item.isAlreadyAdded) {
        true -> stringResource(id = R.string.OrderDetails_Added_Label)
        else -> stringResource(id = R.string.OrderDetails_Add_Label)
    }
    val backgroundColor = when (item.isAlreadyAdded) {
        true -> SecondaryDarkBlue
        else -> PrimaryNavyBlue
    }
    Box(
        modifier = Modifier.padding(SpacingNormal),
    ) {
        PillButton(
            backgroundColor = backgroundColor,
            onClick = if (item.isAlreadyAdded) null else onClick,
        ) {
            SixflagsText.Body(
                text = label,
                textColor = White,
                textSize = TextSizeSmall,
                modifier = Modifier.padding(SpacingXXXXXSmall),
            )
        }
    }
}

@Composable
private fun BoxScope.ScreenActions(
    state: OrderDetailsState,
    addAllOrderItems: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(verticalGradient(colors = WhiteFadeOutGradientColors))
            .padding(
                bottom = NavigationBarHeight + SpacingNormal,
                start = SpacingLarge,
                end = SpacingLarge,
                top = SpacingNormal,
            )
            .align(BottomCenter),
    ) {
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.OrderDetails_AddAll_Label),
            onClick = addAllOrderItems,
            isEnabled = !state.inProgress && state.shouldEnableAddAllCta,
        )
    }
}
