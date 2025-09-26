package com.sixflags.android.features.dining.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue.Hidden
import androidx.compose.material.RadioButton
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.BottomEnd
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.NavigationButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_70
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.SixFlagsShapes
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.features.dining.components.RestaurantExtras
import com.sixflags.android.features.dining.components.rememberShowToolbarState
import com.sixflags.kmp.dining.presentation.diningpass.ApplyCreditViewModel
import com.sixflags.kmp.dining.presentation.diningpass.DiningPassViewModel
import com.sixflags.kmp.dining.presentation.diningpass.model.ApplyCreditAction.ConfirmSelection
import com.sixflags.kmp.dining.presentation.diningpass.model.ApplyCreditAction.ToggleCredit
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction.ApplyDiningPassComplete
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction.DismissPassHolderSheet
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassMealUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassState
import com.sixflags.kmp.dining.presentation.diningpass.model.PassHolderUiModel
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Composable
fun DiningPassScreen(
    viewModel: DiningPassViewModel,
    creditViewModel: ApplyCreditViewModel,
    navigateBack: () -> Unit,
    onDoneClick: () -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val coroutineScope = rememberCoroutineScope()
    val bottomSheetState =
        rememberModalBottomSheetState(
            initialValue = Hidden,
            skipHalfExpanded = true,
            confirmValueChange = { sheetState ->
                if (sheetState == Hidden) viewModel.onViewAction(DismissPassHolderSheet)
                true
            },
        )

    fun toggleSheet(show: Boolean) {
        coroutineScope.launch {
            with(bottomSheetState) {
                if (show) show() else hide()
            }
        }
    }

    LaunchedEffect(key1 = state.displayPassHolderSheet) {
        toggleSheet(state.displayPassHolderSheet)
    }

    ModalBottomSheetLayout(
        sheetState = bottomSheetState,
        sheetShape =
        SixFlagsShapes.large.copy(
            topStart = CornerSize(RadiusLarge),
            topEnd = CornerSize(RadiusLarge),
        ),
        sheetContent = {
            SelectPassholderSheet(
                viewModel = creditViewModel,
                dismiss = { viewModel.onViewAction(DismissPassHolderSheet) },
            )
        },
    ) {
        DiningPassScreenContent(
            state = state,
            navigateBack = navigateBack,
            onDoneClick = {
                viewModel.onViewAction(ApplyDiningPassComplete)
                onDoneClick()
            },
        )
    }

    BackHandler {
        if (bottomSheetState.isVisible) {
            viewModel.onViewAction(DismissPassHolderSheet)
        } else {
            navigateBack()
        }
    }
}

@Composable
private fun DiningPassScreenContent(
    state: DiningPassState,
    navigateBack: () -> Unit,
    onDoneClick: () -> Unit,
) {
    val listState = rememberLazyListState()
    Screen(
        backgroundColor = White,
    ) {
        LazyColumn(
            contentPadding =
            PaddingValues(
                start = SpacingLarge,
                end = SpacingLarge,
                top = StatusBarHeight + ToolbarHeightCollapsed,
                bottom = (ButtonHeight * 2) + SpacingXXXXLarge + NavigationBarHeight,
            ),
            state = listState,
        ) {
            item { DiningPassScreenHeader() }
            itemsIndexed(state.mealItems) { index, item ->
                MealItem(
                    mealItem = item,
                    showDivider = index != state.mealItems.lastIndex,
                    navigateBack = navigateBack,
                )
            }
        }

        val invertBackButton by rememberShowToolbarState(listState = listState)
        NavigationButton(
            modifier =
            Modifier.padding(
                start = SpacingLarge,
                top = StatusBarHeight + SpacingLarge,
            ),
            navigateBack = navigateBack,
            invertBackButton = invertBackButton,
        )

        DiningPassActions(
            onDoneClick = onDoneClick,
            onMakeChanges = navigateBack,
        )
    }
}

@Composable
private fun DiningPassScreenHeader() {
    Column(Modifier.padding(top = SpacingXXXLarge)) {
        SixflagsText.H5(text = stringResource(id = R.string.Restaurants_DiningPass_Label))
        VerticalSpacer(SpacingXXXSmall)
        SixflagsText.Button(
            text = stringResource(id = R.string.DiningPass_EligibleItems_Label),
            textColor = Tertiary,
        )
    }
}

@Composable
private fun AvailableCreditsLoadingContainer() {
    val loadingContainer = @Composable {
        Box(
            modifier =
            Modifier
                .fillMaxWidth()
                .height(ButtonHeight)
                .shimmerBackground(RoundedCornerShape(RadiusLarge)),
        )
    }
    Column(modifier = Modifier.padding(vertical = SpacingXSmall)) {
        loadingContainer()
        VerticalSpacer(SpacingXXXSmall)
        loadingContainer()
    }
}

@Composable
private fun MealItem(
    mealItem: DiningPassMealUiModel,
    showDivider: Boolean,
    navigateBack: () -> Unit,
) {
    Column(modifier = Modifier) {
        VerticalSpacer(size = SpacingXXLarge)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = SpaceBetween,
        ) {
            SixflagsText.Button(
                text = mealItem.name,
                textColor = ColorPrimary,
            )
            SixflagsText.Button(text = mealItem.priceText)
        }
        VerticalSpacer(SpacingXXXSmall)
        Box(modifier = Modifier.fillMaxWidth()) {
            RestaurantExtras(
                showDiningPass = true,
                showFoodOrdering = false,
                diningPassLabel = mealItem.diningPlanLabel,
            )
            SixflagsButton.Primary(
                modifier =
                Modifier
                    .align(BottomEnd)
                    .padding(top = SpacingXSmall),
                text = stringResource(id = R.string.DiningPass_RemoveCredit_CTA),
                onClick = { navigateBack.invoke() },
            )
        }
        VerticalSpacer(SpacingXXLarge)
        if (showDivider) {
            ColumnDivider()
        }
    }
}

@Composable
private fun BoxScope.DiningPassActions(
    onDoneClick: () -> Unit,
    onMakeChanges: () -> Unit,
) {
    Column(
        modifier =
        Modifier
            .fillMaxWidth()
            .align(BottomCenter)
            .background(White)
            .padding(
                top = SpacingXXXSmall,
                start = SpacingLarge,
                end = SpacingLarge,
                bottom = NavigationBarHeight + SpacingLarge,
            ),
        horizontalAlignment = CenterHorizontally,
    ) {
        SixflagsButton.Secondary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.Checkout_MakeChanges_CTA),
            onClick = onMakeChanges,
        )
        VerticalSpacer(SpacingXXXSmall)
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.Action_Done),
            onClick = onDoneClick,
        )
    }
}

@Composable
private fun ColumnScope.SelectPassholderSheet(
    viewModel: ApplyCreditViewModel,
    dismiss: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)

    SixflagsText.H5(
        modifier =
        Modifier
            .align(CenterHorizontally)
            .padding(top = SpacingXXLarge, bottom = SpacingNormal),
        text = stringResource(id = R.string.DiningPass_SelectPassHolder_Header),
    )
    LazyColumn(
        modifier =
        Modifier
            .fillMaxHeight(PERCENT_70)
            .padding(top = SpacingXXXLarge),
    ) {
        itemsIndexed(items = state.passHolders) { index, item ->
            PassHolderRow(
                item = item,
                showDivider = index == state.passHolders.lastIndex,
                toggleOption = { id ->
                    viewModel.onViewAction(ToggleCredit(id))
                },
            )
        }
    }
    SixflagsButton.Secondary(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingLarge),
        text = stringResource(id = R.string.Action_Cancel),
        onClick = dismiss,
    )
    VerticalSpacer(SpacingXXXSmall)
    SixflagsButton.Primary(
        modifier =
        Modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingLarge),
        text = stringResource(id = R.string.Action_Done),
        onClick = { viewModel.onViewAction(ConfirmSelection) },
        isEnabled = state.enableDoneCTA,
    )
    VerticalSpacer(size = NavigationBarHeight + SpacingNormal)
}

@Composable
private fun PassHolderRow(
    item: PassHolderUiModel,
    toggleOption: (String) -> Unit,
    showDivider: Boolean,
) {
    Column(
        modifier = Modifier.padding(top = SpacingLarge, start = SpacingLarge, end = SpacingLarge),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically,
        ) {
            SixflagsText.S4(text = item.label)
            RadioButton(
                selected = item.isSelected,
                onClick = { toggleOption(item.id) },
            )
        }
        VerticalSpacer(size = SpacingLarge)
        if (showDivider) {
            ColumnDivider()
        }
    }
}

private val previewMealItem1 =
    DiningPassMealUiModel(
        indexedLineItemId = "1",
        itemId = "2",
        name = "Bacon Cheeseburger with Fries",
        priceText = "$10.99",
        hasCreditApplied = false,
        diningPlanLabel = "Meal",
        enableApplyCTA = false,
        creditItemId = "",
    )

private val previewMealItem2 =
    DiningPassMealUiModel(
        indexedLineItemId = "3",
        itemId = "4",
        name = "Chicken Bites",
        priceText = "$4.99",
        hasCreditApplied = true,
        diningPlanLabel = "Snack",
        enableApplyCTA = true,
        creditItemId = "",
    )

private val previewState =
    DiningPassState(
        inProgress = false,
        passHolders = emptyList(),
        isCreditSelected = false,
        mealCreditCount = 3,
        snackCreditCount = 7,
        mealItems = listOf(previewMealItem1, previewMealItem2),
        displayPassHolderSheet = false,
    )

@Preview
@Composable
private fun DiningPassScreenContent_Preview() {
    DiningPassScreenContent(previewState, {}, {})
}

@Preview
@Composable
private fun AvailableCreditsLoadingContainer_Preview() {
    AvailableCreditsLoadingContainer()
}
