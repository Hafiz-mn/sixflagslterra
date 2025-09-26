@file:Suppress("TooManyFunctions")

package com.sixflags.android.features.dining.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring.DampingRatioLowBouncy
import androidx.compose.animation.core.Spring.StiffnessMediumLow
import androidx.compose.animation.core.spring
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Checkbox
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.Icon
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue.Expanded
import androidx.compose.material.ModalBottomSheetValue.Hidden
import androidx.compose.material.RadioButton
import androidx.compose.material.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.Unspecified
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.AlertDialog
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.ContentWrapper
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.NavigationButton
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.TooltipWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_70
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toDp
import com.sixflags.android.core.ui.theme.ColorTextCaption
import com.sixflags.android.core.ui.theme.Dimens.BottomNavigationHeight
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.ExtraThumbSize
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.RadiusMedium
import com.sixflags.android.core.ui.theme.Dimens.RadiusSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.SixFlagsShapes
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.dining.R.drawable
import com.sixflags.android.features.dining.components.HeroImage
import com.sixflags.android.features.dining.components.MenuItemQuantityWidget
import com.sixflags.android.features.dining.components.rememberShowToolbarState
import com.sixflags.kmp.core.ui.presentation.core.model.DialogState.MessageWithActions
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState
import com.sixflags.kmp.core.ui.presentation.core.model.SnackState.AlertWithAction
import com.sixflags.kmp.dining.presentation.menuitem.CustomizeItemViewModel
import com.sixflags.kmp.dining.presentation.menuitem.MenuItemViewModel
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.ResetSelection
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.ToggleItem
import com.sixflags.kmp.dining.presentation.menuitem.model.CustomizeItemAction.Update
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.AddToBag
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.DecrementQuantity
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.DeleteItem
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.IncrementQuantity
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemAction.ToggleOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.Header
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.MultiSelectOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemOptionUiModel.SingleSelectOption
import com.sixflags.kmp.dining.presentation.menuitem.model.MenuItemState
import com.sixflags.kmp.utils.UiTags.Checkout.CANCEL_REMOVE_ITEM
import com.sixflags.kmp.utils.UiTags.Checkout.REMOVE_ITEM
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.MenuItem.ADD_TO_BAG
import com.sixflags.kmp.utils.UiTags.MenuItem.CUSTOMIZE_MEAL
import com.sixflags.kmp.utils.UiTags.MenuItem.CUSTOMIZE_MEAL_SUCCESS
import com.sixflags.kmp.utils.UiTags.MenuItem.CUSTOMIZE_MEAL_UPDATE
import com.sixflags.kmp.utils.UiTags.MenuItem.DELETE_MENU_ITEM
import com.sixflags.kmp.utils.UiTags.MenuItem.ITEM_DESCRIPTION
import com.sixflags.kmp.utils.UiTags.MenuItem.ITEM_NAME
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_EXTRA_CALORIE
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_EXTRA_CHECKBOX
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_EXTRA_ITEM
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_EXTRA_PRICE
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_EXTRA_TITLE
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_OPTION_CALORIE
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_OPTION_ITEM
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_OPTION_SELECTOR
import com.sixflags.kmp.utils.UiTags.MenuItem.MENU_OPTION_TITLE
import com.sixflags.kmp.utils.UiTags.MenuItem.NUTRITION_HEADER
import com.sixflags.kmp.utils.UiTags.MenuItem.PILL_LABEL
import com.sixflags.kmp.utils.UiTags.MenuItem.UPDATE_ITEM
import com.sixflags.kmp.utils.UiTags.Navigation.HEADER_IMAGE
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterialApi::class)
@Suppress("LongMethod")
@Composable
fun MenuItemScreen(
    viewModel: MenuItemViewModel,
    customizeViewModel: CustomizeItemViewModel,
    navigateBack: () -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    var shouldSaveCustomizations by rememberSaveable { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()
    val bottomSheetState =
        rememberModalBottomSheetState(
            initialValue = Hidden,
            skipHalfExpanded = true,
        )

    LaunchedEffect(key1 = state.shouldNavigateBack) {
        if (state.shouldNavigateBack) {
            navigateBack()
        }
    }

    // When the bottom sheet state changes, we want to identify if this sheet is changing from a
    // Expanded -> Hidden state, in which case the sheet has been opened and is closing - At this
    // stage we either want to update the selection the user has made, or reset that selection
    LaunchedEffect(bottomSheetState.currentValue, bottomSheetState.targetValue) {
        if (bottomSheetState.currentValue == Expanded && bottomSheetState.targetValue == Hidden) {
            when (shouldSaveCustomizations) {
                true -> customizeViewModel.onViewAction(Update)
                false -> customizeViewModel.onViewAction(ResetSelection)
            }
            shouldSaveCustomizations = false
        }
    }

    fun toggleSheet(show: Boolean) {
        coroutineScope.launch {
            with(bottomSheetState) {
                if (show) show() else hide()
            }
        }
    }

    // If the user presses the device back button when the bottom sheet is open, we'd want to close
    // that sheet. Otherwise we can proceed to navigate back.
    BackHandler {
        if (bottomSheetState.isVisible) {
            toggleSheet(show = false)
        } else {
            navigateBack()
        }
    }

    ModalBottomSheetLayout(
        sheetState = bottomSheetState,
        sheetShape =
        SixFlagsShapes.large.copy(
            topStart = CornerSize(RadiusLarge),
            topEnd = CornerSize(RadiusLarge),
        ),
        sheetContent = {
            CustomizeOrderSheet(
                viewModel = customizeViewModel,
                dismiss = {
                    shouldSaveCustomizations = true
                    toggleSheet(false)
                },
            )
        },
    ) {
        MenuItemScreenContent(
            state = state,
            navigateBack = navigateBack,
            toggleOption = { viewModel.onViewAction(ToggleOption(it)) },
            increaseQuantity = { viewModel.onViewAction(IncrementQuantity) },
            decreaseQuantity = { viewModel.onViewAction(DecrementQuantity) },
            customizeOrder = {
                viewModel.sendFoodCustomizeIntentAnalyticsEvent()
                toggleSheet(true)
            },
            addToBag = { viewModel.onViewAction(AddToBag) },
            onDeleteItem = { viewModel.onViewAction(DeleteItem) },
        )
    }
}

@Suppress("LongMethod")
@Composable
private fun MenuItemScreenContent(
    state: MenuItemState,
    navigateBack: () -> Unit,
    toggleOption: (String) -> Unit,
    increaseQuantity: () -> Unit,
    decreaseQuantity: () -> Unit,
    customizeOrder: () -> Unit,
    addToBag: () -> Unit,
    onDeleteItem: () -> Unit,
) {
    var heroImageHeightPx by remember { mutableStateOf(0) }
    val listState = rememberLazyListState()
    val invertBackButton by rememberShowToolbarState(listState = listState)
    val heroSpacerHeight =
        if (heroImageHeightPx == 0) Zero else heroImageHeightPx.toDp() - SpacingNormal
    val screenTopPadding =
        Modifier.padding(
            horizontal = SpacingLarge,
            vertical = StatusBarHeight + SpacingLarge,
        )
    Screen {
        HeroImage(
            inProgress = state.inProgress,
            imageUrl = state.heroImageUrl,
            setOffset = { heroImageHeightPx = it },
            tag = HEADER_IMAGE,
        )

        Column(modifier = Modifier.fillMaxSize()) {
            ScreenListContent(
                state = state,
                listState = listState,
                toggleOption = toggleOption,
                heroSpacerHeight = heroSpacerHeight,
                increaseQuantity = increaseQuantity,
                decreaseQuantity = decreaseQuantity,
                onDeleteClick = onDeleteItem,
            )
            Filler()
        }
        if (state.showFooterActions) {
            MenuItemActions(
                showCustomizeAction = state.showCustomizeCta,
                addToBagText = state.bagCtaText,
                isBagCtaEnabled = state.isBagCtaEnable,
                onCustomizeClick = customizeOrder,
                onAddToBagClicked = addToBag,
            )
        }
        NavigationButton(
            modifier = screenTopPadding,
            navigateBack = navigateBack,
            invertBackButton = invertBackButton,
        )
        when (val dialogState = state.dialogState) {
            is MessageWithActions -> {
                AlertDialog(
                    title = { SixflagsText.H5(text = dialogState.title) },
                    primaryAction = {
                        SixflagsButton.Primary(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .tag(REMOVE_ITEM),
                            text = stringResource(id = R.string.Bag_RemoveAlert_Action),
                            onClick = dialogState.primaryAction,
                        )
                    },
                    secondaryAction = {
                        SixflagsButton.Secondary(
                            modifier =
                            Modifier
                                .fillMaxWidth()
                                .tag(CANCEL_REMOVE_ITEM),
                            text = stringResource(id = R.string.Action_Cancel),
                            onClick = dialogState.secondaryAction,
                        )
                    },
                    onDismissed = dialogState.secondaryAction,
                )
            }
            else -> {}
        }
        AnimatedAlert(
            modifier = screenTopPadding,
            state = state.snackState,
        )
    }
}

@Composable
private fun AnimatedAlert(
    modifier: Modifier = Modifier,
    state: SnackState,
) {
    AnimatedVisibility(
        modifier = modifier,
        visible = state is AlertWithAction,
        enter =
        slideInHorizontally(
            initialOffsetX = { x -> -x },
            animationSpec =
            spring(
                dampingRatio = DampingRatioLowBouncy,
                stiffness = StiffnessMediumLow,
            ),
        ),
        exit = slideOutHorizontally(targetOffsetX = { x -> -x }),
    ) {
        TooltipWidget(
            modifier = Modifier.tag(CUSTOMIZE_MEAL_SUCCESS),
        ) {
            Icon(
                painter = painterResource(id = R.drawable.ic_stars),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.Button(
                modifier = Modifier.weight(ONE),
                text = (state as? AlertWithAction)?.message.orEmpty(),
            )
            Icon(
                modifier = Modifier.clickable { (state as? AlertWithAction)?.action?.invoke() },
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
        }
    }
}

@Composable
private fun ScreenListContent(
    state: MenuItemState,
    listState: LazyListState,
    toggleOption: (String) -> Unit,
    heroSpacerHeight: Dp,
    increaseQuantity: () -> Unit,
    decreaseQuantity: () -> Unit,
    onDeleteClick: () -> Unit,
) {
    LazyColumn(
        state = listState,
    ) {
        item {
            HeroSpacer(
                height = heroSpacerHeight,
                shouldShowDeleteIcon = state.shouldShowDeleteIcon,
                onDeleteClick = onDeleteClick,
            )
        }
        item { ContentWrapper(roundedTopCorners = true) }
        item {
            MenuItemInfo(
                itemName = state.itemName,
                calorieCaption = state.calorieCaption,
                description = state.description,
                priceText = state.priceText,
            )
        }
        items(state.itemExtras) { item ->
            when (item) {
                is Header -> {
                    ItemsHeaderTitle(
                        headerTitle = item.title,
                        showRequiredPill = item.showRequiredPill,
                    )
                }
                is MultiSelectOption -> {
                    MultiSelectOptionRow(item = item, toggleOption = toggleOption)
                }
                is SingleSelectOption -> {
                    SingleSelectOptionRow(item = item, toggleOption = toggleOption)
                }
            }
        }
        item { NutritionInfo() }
        item {
            QuantityRow(
                quantity = state.quantity,
                increaseQuantity = increaseQuantity,
                decreaseQuantity = decreaseQuantity,
            )
        }
        item {
            // If we have a customize CTA, then we have two buttons, otherwise only 1
            val actionsHeight = state.getActionContainerHeight()
            Box(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .background(White)
                    .height(BottomNavigationHeight + SpacingLarge + actionsHeight),
            )
        }
    }
}

@Composable
private fun MenuItemState.getActionContainerHeight(): Dp {
    return when (showFooterActions) {
        true -> if (showCustomizeCta) ButtonHeight * 2 else ButtonHeight
        false -> Zero
    }
}

@Composable
private fun HeroSpacer(
    height: Dp,
    shouldShowDeleteIcon: Boolean,
    onDeleteClick: () -> Unit,
) {
    Box(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(height),
    ) {
        if (shouldShowDeleteIcon) {
            RoundedIconButton(
                modifier =
                Modifier
                    .tag(DELETE_MENU_ITEM)
                    .align(TopEnd)
                    .padding(
                        horizontal = SpacingLarge,
                        vertical = StatusBarHeight + SpacingLarge,
                    ),
                backgroundColor = White,
                iconRes = drawable.ic_delete,
                iconTint = Unspecified,
                onClick = onDeleteClick,
            )
        }
    }
}

@Composable
private fun MenuItemInfo(
    itemName: String,
    calorieCaption: String,
    description: String,
    priceText: String,
) {
    Column(
        modifier =
        Modifier
            .background(White)
            .padding(horizontal = SpacingLarge),
    ) {
        SixflagsText.H4(
            modifier = Modifier.tag(ITEM_NAME),
            text = itemName,
        )
        VerticalSpacer(size = SpacingXXXXSmall)
        SixflagsText.S4(
            modifier = Modifier.tag(HEADER_SUBTITLE),
            text = calorieCaption,
            textColor = ColorTextCaption,
        )
        if (description.isNotEmpty()) {
            SixflagsText.Body(
                modifier =
                Modifier
                    .tag(ITEM_DESCRIPTION)
                    .padding(top = SpacingXXLarge),
                text = description,
            )
        }
        VerticalSpacer(size = SpacingXXLarge)
        SixflagsText.H5(text = priceText)
        VerticalSpacer(size = SpacingXXXXSmall)
        ColumnDivider()
    }
}

@Composable
private fun NutritionInfo() {
    Column(
        modifier =
        Modifier
            .background(White)
            .padding(horizontal = SpacingLarge),
    ) {
        VerticalSpacer(size = SpacingXXLarge)
        SixflagsText.Body(
            modifier = Modifier.tag(NUTRITION_HEADER),
            text = stringResource(id = R.string.MenuDetail_Nutrition_Title),
        )
        VerticalSpacer(size = SpacingXXXXSmall)
        SixflagsText.S4(
            modifier = Modifier.tag(HEADER_SUBTITLE),
            text = stringResource(id = R.string.MenuDetail_Allergens_Caption),
        )
    }
}

@Composable
private fun QuantityRow(
    quantity: Int,
    increaseQuantity: () -> Unit,
    decreaseQuantity: () -> Unit,
) {
    Column(
        modifier =
        Modifier
            .background(White)
            .fillMaxWidth()
            .padding(horizontal = SpacingLarge),
    ) {
        VerticalSpacer(size = SpacingXXXXLarge)
        MenuItemQuantityWidget(
            modifier = Modifier.fillMaxWidth(),
            quantity = quantity,
            decreaseQuantity = decreaseQuantity,
            increaseQuantity = increaseQuantity,
        )
        VerticalSpacer(size = SpacingXXLarge)
        ColumnDivider()
    }
}

@Composable
private fun ItemsHeaderTitle(
    headerTitle: String,
    showRequiredPill: Boolean = true,
) {
    Row(
        modifier =
        Modifier
            .background(White)
            .fillMaxWidth()
            .padding(start = SpacingLarge, top = SpacingXXLarge, bottom = SpacingXSmall),
        horizontalArrangement = SpaceBetween,
        verticalAlignment = CenterVertically,
    ) {
        SixflagsText.Body(text = headerTitle)
        if (showRequiredPill) {
            SixflagsText.Body(
                modifier =
                Modifier
                    .tag(PILL_LABEL)
                    .padding(end = SpacingLarge)
                    .background(color = TertiaryLight, shape = RoundedCornerShape(SpacingLarge))
                    .padding(horizontal = SpacingXXSmall, vertical = SpacingXXXXXSmall),
                text = stringResource(id = R.string.MenuDetail_Content_Required),
                textSize = TextSizeSmall,
            )
        }
    }
}

@Composable
private fun SingleSelectOptionRow(
    item: SingleSelectOption,
    toggleOption: (String) -> Unit,
) {
    Column(
        modifier =
        Modifier
            .tag(MENU_OPTION_ITEM)
            .background(color = White)
            .padding(top = SpacingLarge, start = SpacingLarge, end = SpacingLarge),
    ) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(end = SpacingLarge),
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically,
        ) {
            RemoteImage(
                modifier =
                Modifier
                    .size(ExtraThumbSize)
                    .clip(RoundedCornerShape(RadiusMedium + RadiusSmall)),
                imageUrl = item.imageUrl,
            )
            HorizontalSpacer(SpacingLarge)
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                SixflagsText.Body(
                    modifier = Modifier.tag(MENU_OPTION_TITLE),
                    text = item.title,
                    textSize = TextSizeSmall,
                )
                VerticalSpacer(size = SpacingXXXXSmall)
                SixflagsText.S4(
                    modifier = Modifier.tag(MENU_OPTION_CALORIE),
                    text = item.calories,
                    textSize = TextSizeSmall,
                )
            }
            RadioButton(
                modifier = Modifier.tag(MENU_OPTION_SELECTOR),
                selected = item.isSelected,
                onClick = { toggleOption(item.id) },
            )
        }
        VerticalSpacer(SpacingLarge)
        ColumnDivider()
    }
}

@Composable
private fun MultiSelectOptionRow(
    item: MultiSelectOption,
    toggleOption: (String) -> Unit,
) {
    Column(
        modifier =
        Modifier
            .tag(MENU_EXTRA_ITEM)
            .background(color = White)
            .padding(top = SpacingXXLarge, start = SpacingLarge, end = SpacingLarge),
    ) {
        Row(
            modifier =
            Modifier
                .fillMaxWidth(),
            verticalAlignment = CenterVertically,
        ) {
            SixflagsText.Body(
                modifier =
                Modifier
                    .tag(MENU_EXTRA_TITLE)
                    .weight(ONE),
                text = item.title,
                textSize = TextSizeSmall,
            )
            SixflagsText.S4(
                modifier = Modifier.tag(MENU_EXTRA_CALORIE),
                text = item.calories,
                textSize = TextSizeSmall,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.Pill(
                modifier = Modifier.tag(MENU_EXTRA_PRICE),
                text = item.price,
                textSize = TextSizeSmall,
            )
            Checkbox(
                modifier = Modifier.tag(MENU_EXTRA_CHECKBOX),
                checked = item.isSelected,
                onCheckedChange = { toggleOption(item.id) },
            )
        }
        VerticalSpacer(SpacingLarge)
        ColumnDivider()
    }
}

@Composable
private fun BoxScope.MenuItemActions(
    showCustomizeAction: Boolean,
    isBagCtaEnabled: Boolean,
    addToBagText: String,
    onCustomizeClick: () -> Unit,
    onAddToBagClicked: () -> Unit,
) {
    Column(
        modifier =
        Modifier
            .align(BottomCenter)
            .fillMaxWidth()
            .background(White)
            .padding(
                start = SpacingLarge,
                end = SpacingLarge,
                top = SpacingNormal,
                bottom = SpacingXLarge + NavigationBarHeight,
            ),
    ) {
        if (showCustomizeAction) {
            SixflagsButton.Secondary(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .tag(CUSTOMIZE_MEAL),
                text = stringResource(id = R.string.MenuDetail_Action_Customize),
                onClick = onCustomizeClick,
            )
            VerticalSpacer(size = SpacingXXXXSmall)
        }
        SixflagsButton.Primary(
            modifier =
            Modifier
                .fillMaxWidth()
                .tag(
                    if (addToBagText ==
                        stringResource(id = R.string.MenuDetail_Action_AddToBag)
                    ) {
                        ADD_TO_BAG
                    } else {
                        UPDATE_ITEM
                    },
                ),
            text = addToBagText,
            onClick = onAddToBagClicked,
            isEnabled = isBagCtaEnabled,
        )
    }
}

@Composable
private fun ColumnScope.CustomizeOrderSheet(
    viewModel: CustomizeItemViewModel,
    dismiss: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    SixflagsText.H5(
        modifier =
        Modifier
            .tag(HEADER_TITLE)
            .align(CenterHorizontally)
            .padding(top = SpacingLarge, bottom = SpacingNormal),
        text = stringResource(id = R.string.MenuDetail_Customize_Header),
    )
    LazyColumn(modifier = Modifier.fillMaxHeight(PERCENT_70)) {
        item {
            ItemsHeaderTitle(
                headerTitle = stringResource(id = R.string.MenuDetail_Customize_SectionHeader),
                showRequiredPill = false,
            )
        }
        items(state.items) { item ->
            MultiSelectOptionRow(
                item = item,
                toggleOption = { viewModel.onViewAction(ToggleItem(item.id)) },
            )
        }
    }
    SixflagsButton.Primary(
        modifier =
        Modifier
            .tag(CUSTOMIZE_MEAL_UPDATE)
            .fillMaxWidth()
            .padding(horizontal = SpacingLarge),
        text = stringResource(id = R.string.MenuDetail_Customize_ActionText),
        onClick = dismiss,
    )
    VerticalSpacer(size = NavigationBarHeight + SpacingNormal)
}

@Preview
@Composable
private fun SingleSelectOptionRow_Preview() {
    val item1 =
        SingleSelectOption(
            "1",
            "Substitute an apple with a really long name to see how the UI looks with strange " +
                "odd cases where someone has made a weirdly long name for a modifier",
            "",
            "",
            "70 kcal",
            "$1.45",
            true,
        )
    val item2 =
        SingleSelectOption("2", "Substitute a Side Garden Salad", "", "", "90 kcal", "$0.99", false)
    val options = listOf(item1, item2, item1, item2)
    val item3 =
        MultiSelectOption(
            "3",
            "Add Bacon Cheddar with a really really long name that spans across multiple lines " +
                "to see how the text looks in crazy unusual cases",
            "123 kcal",
            "$1.99",
            true,
        )
    val item4 = MultiSelectOption("4", "Add Jalapeño Peppers", "123 kcal", "$1.99", false)
    val extras = listOf(item3, item4, item3, item4)
    Column {
        ItemsHeaderTitle("Choose your option")
        options.forEach { item -> SingleSelectOptionRow(item = item) {} }
        VerticalSpacer(size = SpacingXXLarge)
        ItemsHeaderTitle("Choose your extras", false)
        extras.forEach { item -> MultiSelectOptionRow(item = item) {} }
    }
}
