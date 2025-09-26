package com.sixflags.android.features.dining.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.ImageListItem
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.loading.LoadingListItem
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.LIST_LOADING_ITEM_COUNT
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.dining.R
import com.sixflags.kmp.dining.presentation.orders.list.FoodOrderListViewModel
import com.sixflags.kmp.dining.presentation.orders.list.model.FoodOrderListState
import com.sixflags.kmp.dining.presentation.orders.list.model.FoodOrderUiModel
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.Dining.FOOD_ORDER
import com.sixflags.kmp.utils.UiTags.Dining.RESTAURANT_NAME
import com.sixflags.kmp.utils.UiTags.Dining.TRANSACTION_ID

@Composable
fun FoodOrderListScreen(
    viewModel: FoodOrderListViewModel,
    openFoodOrderDetail: (orderId: String) -> Unit,
    navigateBack: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    setStatusBarColors(isDarkIcons = true)

    FoodOrderListScreenContent(
        state = state,
        openFoodOrderDetail = openFoodOrderDetail,
        navigateBack = navigateBack,
    )
}

@Composable
private fun FoodOrderListScreenContent(
    state: FoodOrderListState,
    openFoodOrderDetail: (orderId: String) -> Unit,
    navigateBack: () -> Unit,
) {
    val listState = rememberLazyListState()
    Screen(backgroundColor = White) {
        FoodOrderList(
            isLoading = state.inProgress,
            items = state.items.toImmutableList(),
            listState = listState,
            onOrderClick = openFoodOrderDetail,
        )
        BackButton(
            listState = listState,
            navigateBack = navigateBack,
        )
    }
}

@Composable
private fun FoodOrderList(
    isLoading: Boolean,
    items: ImmutableList<FoodOrderUiModel>,
    listState: LazyListState,
    onOrderClick: (orderId: String) -> Unit,
) {
    LazyColumn(
        state = listState,
    ) {
        item { HeaderText() }
        when {
            isLoading -> loadingContent()
            else -> contentItems(items, onOrderClick)
        }
    }
}

@Composable
private fun HeaderText() {
    SixflagsText.H5(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(
                start = SpacingLarge,
                top = SpacingLarge + ToolbarHeightCollapsed + StatusBarHeight,
                bottom = SpacingXXXLarge,
            )
            .tag(HEADER_TITLE),
        text = stringResource(id = R.string.FoodOrderList_Header_Text),
    )
}

@OptIn(ExperimentalFoundationApi::class)
private fun LazyListScope.loadingContent() {
    items(LIST_LOADING_ITEM_COUNT) {
        LoadingListItem(
            modifier =
            Modifier
                .padding(horizontal = SpacingLarge)
                .animateItemPlacement(),
        )
        ColumnDivider(startIndent = SpacingLarge, endIndent = SpacingLarge)
    }
}

@OptIn(ExperimentalFoundationApi::class)
fun LazyListScope.contentItems(
    items: List<FoodOrderUiModel>,
    onOrderClick: (String) -> Unit,
) {
    items(items = items, key = { it.id }) { uiModel ->
        FoodOrderListItem(
            modifier = Modifier.animateItemPlacement(),
            title = uiModel.restaurantName,
            caption = uiModel.caption,
            imageUrl = uiModel.thumbnailUrl,
            onClick = { onOrderClick(uiModel.id) },
        )
        ColumnDivider(startIndent = SpacingLarge, endIndent = SpacingLarge)
    }
}

@Composable
private fun FoodOrderListItem(
    modifier: Modifier = Modifier,
    title: String,
    caption: String,
    imageUrl: String,
    onClick: () -> Unit,
) {
    ImageListItem(
        modifier = modifier.tag(FOOD_ORDER),
        imageUrl = imageUrl,
        onClick = onClick,
    ) { innerModifier ->
        Column(innerModifier) {
            SixflagsText.S5(
                modifier = Modifier.tag(RESTAURANT_NAME),
                text = title,
                textColor = ColorPrimary,
            )
            VerticalSpacer(size = SpacingXXXSmall)
            SixflagsText.Caption(
                modifier = Modifier.tag(TRANSACTION_ID),
                text = caption,
                textColor = Tertiary,
            )
        }
    }
}

@Composable
private fun BackButton(
    listState: LazyListState,
    navigateBack: () -> Unit,
) {
    val showAltBackButton by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > SCROLL_OFFSET ||
                listState.firstVisibleItemIndex > ZERO
        }
    }

    RoundedIconButton(
        modifier =
        Modifier
            .padding(
                start = SpacingLarge,
                top = StatusBarHeight + SpacingLarge,
            )
            .tag(BACK_BUTTON),
        iconRes = R.drawable.ic_back,
        onClick = navigateBack,
        backgroundColor = if (showAltBackButton) PrimaryNavyBlue else White,
        iconTint = if (showAltBackButton) White else PrimaryNavyBlue,
    )
}

private const val SCROLL_OFFSET = 200

@Preview
@Composable
private fun FoodOrderListScreenContent_Preview() {
    val items =
        List(10) {
            FoodOrderUiModel(
                "1",
                "Casa De Churros",
                "",
                "May 03 2023 . CASA029391",
            )
        }
    val state =
        FoodOrderListState(
            inProgress = false,
            items = items,
        )
    FoodOrderListScreenContent(
        state = state,
        openFoodOrderDetail = {},
        navigateBack = {},
    )
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun FoodOrderWidget_Preview() {
    FoodOrderListItem(
        title = "Casa De Churros",
        caption = "May 03 2023 . CASA029391",
        imageUrl = "",
        onClick = {},
    )
}
