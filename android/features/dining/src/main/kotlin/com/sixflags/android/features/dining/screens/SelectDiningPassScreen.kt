package com.sixflags.android.features.dining.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Checkbox
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.material.RadioButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.KeyboardArrowUp
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.BottomNavInactiveIconGrey
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.MealCreditRedeemedCardBackground
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.PrimaryBrown
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.kmp.dining.presentation.diningpass.DiningPassViewModel
import com.sixflags.kmp.dining.presentation.diningpass.model.CreditDetailsUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassAction
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassMealUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.DiningPassState
import com.sixflags.kmp.dining.presentation.diningpass.model.EligibleItemsUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.PassDetailsUiModel
import com.sixflags.kmp.dining.presentation.diningpass.model.UiCreditStatus
import com.sixflags.kmp.dining.presentation.diningpass.model.UiCreditType
import com.sixflags.kmp.utils.UiTags

@Composable
fun SelectDiningPassScreen(
    viewModel: DiningPassViewModel,
    navigateBack: () -> Unit,
    doneApplyingPass: () -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    SelectDiningPassScreenContent(
        state = state,
        navigateBack = navigateBack,
        doneApplyingPass = doneApplyingPass,
        onFoodCreditSelected = { creditItem ->
            viewModel.onViewAction(DiningPassAction.SelectCredit(creditItem))
        },
        onSelectMealItem = { eligibleItem: EligibleItemsUiModel ->
            viewModel.onViewAction(
                if (eligibleItem.isSelected) {
                    DiningPassAction.RemoveCredit(eligibleItem)
                } else {
                    DiningPassAction.ApplyCredit(eligibleItem)
                },
            )
        },
        onRemoveCredits = {
            viewModel.onViewAction(DiningPassAction.ClearCredits)
        },
    )
}

@Composable
fun SelectDiningPassScreenContent(
    state: DiningPassState,
    navigateBack: () -> Unit,
    doneApplyingPass: () -> Unit,
    onFoodCreditSelected: (CreditDetailsUiModel) -> Unit,
    onSelectMealItem: (EligibleItemsUiModel) -> Unit,
    onRemoveCredits: () -> Unit,
) {
    val listState = rememberLazyListState()
    Screen(backgroundColor = Color.White) {
        LazyColumn(
            contentPadding = PaddingValues(
                start = Dimens.SpacingNormal,
                end = Dimens.SpacingNormal,
                top = StatusBarHeight,
                bottom = (Dimens.ButtonHeight * 2) + Dimens.SpacingXXXXLarge + NavigationBarHeight,
            ),
            state = listState,
        ) {
            // Toolbar
            item {
                DiningPassScreenHeader()
                VerticalSpacer(size = Dimens.SpacingNormal)
            }

            // Loading Shimmer
            item {
                AnimatedVisibility(
                    state.inProgress,
                    enter = fadeIn(),
                    exit = fadeOut(),
                ) {
                    AvailableCreditsLoadingContainer()
                }
            }

            // Dining Passes
            items(state.passHolders) { passHolder ->
                val isPreSelectedPass = passHolder.credits.any { it.isSelected }
                ExpandablePassHolderSection(
                    modifier = Modifier.padding(vertical = Dimens.SpacingXXXSmall),
                    title = passHolder.title,
                    shouldShowExpanded = isPreSelectedPass,
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXXXXSmall)) {
                        passHolder.credits.forEach { credit ->
                            CreditContainer(
                                credit = credit,
                                onCreditCardSelected = onFoodCreditSelected,
                                onSelectMealItem = onSelectMealItem,
                            )
                        }
                    }
                }
            }
        }

        // Screen Action Buttons
        SelectDiningPassActions(
            isCreditSelected = state.isCreditSelected,
            doneApplyingPass = {
                if (state.isCreditSelected) doneApplyingPass() else navigateBack()
            },
            onRemoveCredits = {
                onRemoveCredits()
                navigateBack()
            },
        )
    }
}

@Composable
private fun DiningPassScreenHeader() {
    Column(Modifier.padding(top = Dimens.SpacingXXXLarge)) {
        SixflagsText.H5(text = stringResource(id = R.string.DiningPass_ApplyDiningPass_Label))
        VerticalSpacer(Dimens.SpacingXXXSmall)
        SixflagsText.S4(
            text = stringResource(id = R.string.DiningPass_SelectPassholder_Label),
            textColor = ColorText,
        )
    }
}

@Composable
private fun AvailableCreditsLoadingContainer() {
    val loadingContainer = @Composable {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(Dimens.ButtonHeight)
                .shimmerBackground(RoundedCornerShape(Dimens.RadiusLarge)),
        )
    }
    Column(
        modifier = Modifier.padding(vertical = Dimens.SpacingXSmall),
        verticalArrangement = Arrangement.spacedBy(Dimens.SpacingXXXXSmall),
    ) {
        repeat(times = 6) {
            loadingContainer()
        }
    }
}

@Composable
fun ExpandablePassHolderSection(
    modifier: Modifier = Modifier,
    title: String,
    shouldShowExpanded: Boolean = false,
    content: @Composable () -> Unit,
) {
    var isExpanded by rememberSaveable { mutableStateOf(shouldShowExpanded) }
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        SectionTitle(
            isExpanded = isExpanded,
            title = title,
            onExpanded = {
                isExpanded = !isExpanded
            },
        )

        AnimatedVisibility(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = Dimens.SpacingXSmall),
            visible = isExpanded,
        ) {
            content()
        }
    }
}

@Composable
fun SectionTitle(
    modifier: Modifier = Modifier,
    isExpanded: Boolean,
    title: String,
    onExpanded: () -> Unit,
) {
    val icon = if (isExpanded) Icons.Rounded.KeyboardArrowUp else Icons.Rounded.KeyboardArrowDown
    Column {
        Row(
            horizontalArrangement = Arrangement.SpaceBetween,
            modifier = modifier
                .fillMaxWidth()
                .padding(bottom = Dimens.SpacingXSmall)
                .clickable {
                    onExpanded()
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            SixflagsText.S4(
                modifier = Modifier
                    .weight(1f)
                    .tag(UiTags.DiningPass.PASS_HOLDER),
                text = title,
                textSize = Dimens.TextSizeMedium,
            )
            Image(
                modifier = Modifier.size(Dimens.IconDefault),
                imageVector = icon,
                contentDescription = null,
            )
        }
        Divider()
    }
}

@Composable
fun CreditContainer(
    modifier: Modifier = Modifier,
    credit: CreditDetailsUiModel,
    onCreditCardSelected: (CreditDetailsUiModel) -> Unit,
    onSelectMealItem: (EligibleItemsUiModel) -> Unit,
) {
    val backgroundColor = when (credit.status.type) {
        UiCreditType.REDEEMED -> MealCreditRedeemedCardBackground
        UiCreditType.COOLING_OFF, UiCreditType.UNAVAILABLE -> BottomNavInactiveIconGrey.copy(
            alpha = UiConstants.ALPHA_70,
        )

        else -> PastelGreen
    }

    val textColor = when (credit.status.type) {
        UiCreditType.COOLING_OFF, UiCreditType.UNAVAILABLE -> Color.White
        else -> TertiaryDarkGreen
    }
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.RadiusLarge))
            .background(backgroundColor)
            .padding(Dimens.SpacingNormal),
    ) {
        Row(
            modifier = modifier.tag(UiTags.DiningPass.DINING_CREDIT_BANNER),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.SpacingXSmall),
        ) {
            Icon(
                modifier = Modifier.size(Dimens.IconDefault),
                painter = painterResource(id = com.sixflags.android.dining.R.drawable.ic_dining_pass),
                contentDescription = null,
                tint = textColor,
            )
            Column(modifier = Modifier.weight(1f)) {
                val creditTitle = buildAnnotatedString {
                    append(credit.title)
                    if (credit.status.type == UiCreditType.REDEEMED) {
                        withStyle(style = SpanStyle(color = PrimaryBrown)) {
                            append(stringResource(id = R.string.DiningPass_Redeemed_Label))
                        }
                    }
                }
                SixflagsText.Body(
                    text = "",
                    annotatedText = creditTitle,
                    textColor = textColor,
                )
                if (credit.status.subtitle.isNotBlank()) {
                    SixflagsText.Caption(
                        text = credit.status.subtitle,
                        textColor = textColor,
                    )
                }
            }
            if (credit.status.type == UiCreditType.AVAILABLE) {
                RadioButton(
                    selected = credit.isSelected,
                    onClick = { onCreditCardSelected(credit) },
                )
            }
        }

        AnimatedVisibility(visible = credit.isSelected) {
            Column {
                credit.eligibleItems.forEach { mealItem: EligibleItemsUiModel ->
                    MealItem(
                        mealItem = mealItem,
                        onSelectMealItem = onSelectMealItem,
                    )
                }
            }
        }
    }
}

@Composable
fun MealItem(
    mealItem: EligibleItemsUiModel,
    onSelectMealItem: (EligibleItemsUiModel) -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        SixflagsText.Body(
            text = mealItem.title,
            textColor = if (mealItem.enableCTA) ColorText else ColorText.copy(alpha = UiConstants.ALPHA_50),
        )
        Spacer(modifier = Modifier.weight(2f))
        SixflagsText.Button(
            text = mealItem.price,
            textColor = if (mealItem.enableCTA) ColorText else ColorText.copy(alpha = UiConstants.ALPHA_50),
        )
        Spacer(modifier = Modifier.weight(1f))
        Checkbox(
            checked = mealItem.isSelected,
            onCheckedChange = {
                onSelectMealItem(mealItem)
            },
            enabled = mealItem.enableCTA,
        )
    }
}

@Composable
private fun BoxScope.SelectDiningPassActions(
    isCreditSelected: Boolean,
    doneApplyingPass: () -> Unit,
    onRemoveCredits: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .align(Alignment.BottomCenter)
            .background(Color.White)
            .padding(
                top = Dimens.SpacingXXXSmall,
                start = Dimens.SpacingLarge,
                end = Dimens.SpacingLarge,
                bottom = NavigationBarHeight + Dimens.SpacingLarge,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        SixflagsButton.Secondary(
            modifier = Modifier.fillMaxWidth(),
            isEnabled = isCreditSelected,
            text = stringResource(id = R.string.SelectDiningPassScreen_RemoveCredits_CTA),
            onClick = onRemoveCredits,
        )

        VerticalSpacer(size = Dimens.SpacingXXSmall)

        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.General_Action_Proceed),
            onClick = doneApplyingPass,
        )
    }
}

@Preview
@Composable
fun SelectDiningPassScreenContent_Preview() {
    SelectDiningPassScreenContent(
        state = DiningPassState(
            inProgress = false,
            passHolders = listOf(
                PassDetailsUiModel(
                    title = "Somesh (3 Meal/ 0 Snacks)",
                    credits = listOf(
                        CreditDetailsUiModel(
                            title = "1 Meal Credit Available",
                            status = UiCreditStatus(UiCreditType.AVAILABLE).apply {
                                subtitle = "20 minutes after the above meal is redeemed"
                            },
                            eligibleItems = listOf(
                                EligibleItemsUiModel(
                                    indexedId = "1",
                                    id = "1",
                                    title = "Burger",
                                    quantity = 2,
                                    price = "21.4",
                                    uuid = "331",
                                    diningPlanType = "Meal",
                                    enableCTA = true,
                                    isSelected = true,
                                    diningPassMealUiModel = DiningPassMealUiModel(
                                        indexedLineItemId = "21",
                                        itemId = "32",
                                        name = "Burger",
                                        priceText = "232",
                                        hasCreditApplied = true,
                                        diningPlanLabel = "323",
                                        enableApplyCTA = true,
                                        creditItemId = "",
                                    ),
                                    creditId = "121",
                                    creditItemId = "101",
                                ),
                            ),
                            isSelected = false,
                            creditId = "121",
                            type = "Meal",
                        ),
                    ),
                    mealCreditCount = 2,
                    snackCreditCount = 0,
                ),
            ),
            isCreditSelected = false,
            mealCreditCount = 1,
            snackCreditCount = 1,
            mealItems = emptyList(),
            displayPassHolderSheet = false,
        ),
        navigateBack = {},
        doneApplyingPass = {},
        onFoodCreditSelected = {},
        onSelectMealItem = {},
        onRemoveCredits = {},
    )
}
