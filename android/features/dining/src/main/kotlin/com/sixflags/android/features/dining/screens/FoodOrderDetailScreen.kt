package com.sixflags.android.features.dining.screens

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.BottomNavigationHeight
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.dining.R
import com.sixflags.android.features.dining.components.OrderTotalWidget
import com.sixflags.android.features.dining.components.StatusContainer
import com.sixflags.android.features.dining.components.rememberShowToolbarState
import com.sixflags.kmp.dining.presentation.model.BagTotalState
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel
import com.sixflags.kmp.dining.presentation.orders.detail.FoodOrderDetailViewModel
import com.sixflags.kmp.dining.presentation.orders.detail.model.FoodOrderDetailState
import com.sixflags.kmp.dining.presentation.orders.detail.model.FoodOrderItemUiModel
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.Orders.DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Orders.ITEM_NAME
import com.sixflags.kmp.utils.UiTags.Orders.ITEM_PRICE

@Composable
fun FoodOrderDetailScreen(
    viewModel: FoodOrderDetailViewModel,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)
    FoodOrderDetailScreenContent(
        state = state,
        navigateToMap = navigateToMap,
        navigateBack = navigateBack,
    )
}

@Composable
private fun FoodOrderDetailScreenContent(
    state: FoodOrderDetailState,
    navigateToMap: () -> Unit,
    navigateBack: () -> Unit,
) {
    val listState = rememberLazyListState()
    Screen(backgroundColor = White) {
        val isScrolled by rememberShowToolbarState(listState = listState)
        FoodOrderListContent(
            listState = listState,
            state = state,
        )
        RoundedIconButton(
            modifier = Modifier
                .align(TopEnd)
                .padding(top = SpacingLarge + StatusBarHeight, end = SpacingLarge)
                .tag(BACK_BUTTON),
            iconRes = R.drawable.ic_close,
            onClick = navigateBack,
            backgroundColor = if (isScrolled) PrimaryNavyBlue else White,
            iconTint = if (isScrolled) White else PrimaryNavyBlue,
        )
        if (state.showDirectionsCta) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .align(BottomCenter)
                    .padding(
                        horizontal = SpacingLarge,
                        vertical = SpacingLarge + BottomNavigationHeight,
                    ),
            ) {
                SixflagsButton.Primary(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tag(DIRECTIONS_CTA),
                    text = stringResource(id = R.string.FoodOrderDetail_Action_Directions),
                    onClick = navigateToMap,
                    leadingIcon = R.drawable.ic_direction_arrow,
                )
            }
        }
    }
}

@Composable
private fun FoodOrderListContent(
    listState: LazyListState,
    state: FoodOrderDetailState,
) {
    val screenContentPadding = Modifier.padding(horizontal = SpacingLarge)
    val footerPadding = if (state.showDirectionsCta) {
        BottomNavigationHeight + SpacingLarge + ButtonHeight + SpacingLarge
    } else {
        BottomNavigationHeight + SpacingLarge
    }
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            top = StatusBarHeight + ToolbarHeightCollapsed + SpacingNormal,
            bottom = footerPadding,
        ),
    ) {
        item {
            OrderHeader(
                modifier = screenContentPadding,
                restaurantName = state.restaurantName,
                headerText = state.headerText,
            )
        }
        item {
            StatusContainer(
                modifier = screenContentPadding.padding(vertical = SpacingLarge),
                status = state.statusText,
            )
        }
        item {
            SixflagsText.H5(
                modifier = screenContentPadding,
                text = stringResource(id = R.string.FoodOrderDetail_YourOrder_Title),
            )
        }
        items(state.items) { uiModel ->
            VerticalSpacer(size = SpacingLarge)
            FoodOrderListItem(
                modifier = screenContentPadding,
                item = uiModel,
            )
            VerticalSpacer(size = SpacingLarge)
            ColumnDivider(startIndent = SpacingLarge, endIndent = SpacingLarge)
        }
        item {
            OrderTotalWidget(
                modifier = screenContentPadding,
                orderTotalUiModel = state.orderTotals,
            )
        }
    }
}

@Composable
private fun OrderHeader(
    modifier: Modifier = Modifier,
    restaurantName: String,
    headerText: String,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        SixflagsText.Body(
            modifier = Modifier.tag(HEADER_SUBTITLE),
            text = restaurantName,
            textColor = Tertiary,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.H4(
            modifier = Modifier.tag(HEADER_TITLE),
            text = headerText,
        )
    }
}

@Composable
private fun FoodOrderListItem(
    modifier: Modifier = Modifier,
    item: FoodOrderItemUiModel,
) {
    Column(modifier.fillMaxWidth()) {
        Row(Modifier.fillMaxWidth()) {
            SixflagsText.Body(
                modifier = Modifier
                    .weight(ONE)
                    .tag(ITEM_NAME),
                text = item.title,
            )
            SixflagsText.Body(
                modifier = Modifier.tag(ITEM_PRICE),
                text = item.price,
            )
        }
        VerticalSpacer(size = SpacingXXXSmall)
        item.captions.forEach { caption ->
            SixflagsText.S4(
                text = caption,
                textColor = Tertiary,
                textSize = TextSizeSmall,
            )
        }
    }
}

// region Previews
@Preview
@Composable
private fun FoodOrderDetailScreenContent_Preview() {
    FoodOrderDetailScreenContent(
        state = previewState,
        navigateToMap = {},
        navigateBack = {},
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun FoodOrderListItem_Preview() {
    FoodOrderListItem(item = previewState.items.first())
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun OrderHeader_Preview() {
    OrderHeader(
        restaurantName = previewState.restaurantName,
        headerText = previewState.headerText,
    )
}

private val previewListItem = FoodOrderItemUiModel(
    title = "Bacon Cheeseburger with Fries",
    captions = listOf(
        "Add Ranch to your Fries",
        "No tomato",
        "Coke Zero",
        "No Cheese",
    ),
    price = "$10.99",
)

private val previewState = FoodOrderDetailState(
    inProgress = false,
    error = null,
    restaurantName = "Casa De Churros",
    headerText = "Order #CAS09C8",
    statusText = "Order In Progress",
    items = listOf(previewListItem, previewListItem, previewListItem),
    totalState = BagTotalState(
        inProgress = false,
        error = null,
        itemTotal = "$35.86",
        taxTotal = "$2.03",
        discount = "",
        total = "$37.89",
    ),
    showDirectionsCta = true,
    orderTotals = OrderTotalUiModel(
        inProgress = false,
        error = null,
        lines = emptyList(),
        grandTotalText = "$37.89",
    ),
)
// endregion
