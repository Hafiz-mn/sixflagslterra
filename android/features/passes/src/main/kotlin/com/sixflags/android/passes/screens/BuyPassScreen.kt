package com.sixflags.android.passes.screens

import android.content.Context
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.constraintlayout.compose.ConstraintLayout
import com.sixflags.android.core.ui.components.BuyPassCard
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_10
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.extensions.toDp
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorTextBlueMagenta
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconXXLarge
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.SixFlagsTypography
import com.sixflags.android.passes.R
import com.sixflags.kmp.core.ui.model.PassColorUiModel
import com.sixflags.kmp.passes.presentation.buypass.list.BuyPassViewModel
import com.sixflags.kmp.passes.presentation.buypass.list.model.BuyPassAction.Retry
import com.sixflags.kmp.passes.presentation.buypass.list.model.BuyPassState
import com.sixflags.kmp.passes.presentation.buypass.model.PassCaptionText
import com.sixflags.kmp.passes.presentation.buypass.model.PassProductUiModel
import com.sixflags.kmp.passes.presentation.buypass.model.Style
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_BENEFITS_CTA
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_CARD
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun BuyPassScreen(
    viewModel: BuyPassViewModel,
    navigateBack: () -> Unit,
    navigateToPassDetail: (id: String) -> Unit,
    openWebView: (Context, String) -> Unit,
) {
    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    BuyPassScreenContent(
        state = state,
        navigateBack = navigateBack,
        navigateToPassDetail = navigateToPassDetail,
        retry = { viewModel.onViewAction(Retry) },
        onBuyClick = { passId, purchaseUrl ->
            openWebView(context, purchaseUrl)
        },
    )
}

@Composable
private fun BuyPassScreenContent(
    state: BuyPassState,
    navigateBack: () -> Unit,
    navigateToPassDetail: (id: String) -> Unit,
    retry: () -> Unit,
    onBuyClick: (String, String) -> Unit,
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()
    var isCollapsed by rememberSaveable { mutableStateOf(true) }
    val (passCardHeight, setPassCardHeight) = rememberSaveable { mutableIntStateOf(0) }
    // Workout the distance between the top of two cards, assuming that the following card
    // should be positioned at 30% of the height of the previous card.
    val collapsedOffset = (passCardHeight.toFloat() * COLLAPSED_CARD_OFFSET)
    // Using that distance, workout the [Dp] of the space between the top of the two cards
    // (given the expected position of the following card)
    val collapsedCardSpacing = (collapsedOffset - passCardHeight).toDp()
    // Animate this DP between when the cards should or shouldn't be collapsed
    val listItemSpacing by animateDpAsState(
        targetValue = if (isCollapsed) collapsedCardSpacing else Zero,
        label = "card_collapsed",
    )
    // Collapsing the cards will also collapse the first card over the header (as the header is
    // also a scrollable item in the list). So here we workout an additional spacing height for
    // when the list items are collapsed to ensure the first card does not overlap the header.
    val listHeaderSpacing by animateDpAsState(
        targetValue = if (isCollapsed) {
            collapsedCardSpacing.unaryMinus().times(COLLAPSED_CARD_MULTIPLIER)
        } else {
            Zero
        },
        label = "card_collapsed_top_space",
    )
    Screen(
        backgroundColor = White,
        isLoading = state.inProgress,
        errorMessage = state.error,
        onRetry = retry,
    ) {
        BuyPassesList(
            passes = state.passes.toImmutableList(),
            membership = state.memberships.toImmutableList(),
            parkName = state.parkName,
            listState = listState,
            listItemSpacing = listItemSpacing,
            listHeaderSpacing = listHeaderSpacing,
            onCardMeasured = setPassCardHeight,
            onBenefitsClicked = navigateToPassDetail,
            onCardClicked = { index ->
                isCollapsed = !isCollapsed
                if (!isCollapsed) {
                    coroutineScope.launch {
                        // We need a slight delay here in order to allow the animation of
                        // cards to resolve in order to scroll to the updated position of the item
                        delay(CARD_SCROLL_DELAY)
                        listState.animateScrollToItem(index + 1)
                    }
                }
            },
            onBuyClicked = onBuyClick,
            isCollapsed = isCollapsed,
        )

        RoundedIconButton(
            modifier = Modifier.padding(start = SpacingLarge, top = SpacingLarge + StatusBarHeight),
            iconRes = R.drawable.ic_back,
            backgroundColor = White,
            iconTint = ColorPrimary,
            onClick = navigateBack,
        )
    }
}

private const val CARD_SCROLL_DELAY = 300L
private const val COLLAPSED_CARD_OFFSET = 0.50F
private const val COLLAPSED_CARD_MULTIPLIER = 1.80F
private const val COLLAPSED_MEMBERSHIP_TITLE_MULTIPLIER = 1.15F
private const val COLLAPSED_MEMBERSHIP_CARD_MULTIPLIER = 0.70F
private const val MEMBERSHIP_EXTRA_ITEM = 3

@Composable
private fun BuyPassesList(
    passes: ImmutableList<PassProductUiModel>,
    membership: ImmutableList<PassProductUiModel>,
    parkName: String,
    listState: LazyListState,
    listItemSpacing: Dp,
    listHeaderSpacing: Dp,
    onCardMeasured: (height: Int) -> Unit,
    onCardClicked: (index: Int) -> Unit,
    onBenefitsClicked: (id: String) -> Unit,
    onBuyClicked: (String, String) -> Unit,
    isCollapsed: Boolean,
) {
    LazyColumn(
        state = listState,
        contentPadding = PaddingValues(
            start = SpacingLarge,
            end = SpacingLarge,
            top = StatusBarHeight + ToolbarHeightCollapsed + SpacingNormal,
            bottom = NavigationBarHeight,
        ),
        verticalArrangement = Arrangement.spacedBy(listItemSpacing),
    ) {
        item { BuyPassesHeader(parkName, passes.size) }
        item { VerticalSpacer(size = listHeaderSpacing) }
        itemsIndexed(passes) { index, pass ->
            PassProductCard(
                modifier = Modifier.onGloballyPositioned { coordinates ->
                    // We only need to measure the first card as each are all the same size.
                    if (index == 0) {
                        onCardMeasured(coordinates.size.height)
                    }
                },
                pass = pass,
                onClick = { onCardClicked(index) },
                onBenefitsClicked = { onBenefitsClicked(pass.id) },
                onBuyClicked = { onBuyClicked(pass.id, pass.purchaseUrl) },
                isCollapsed = isCollapsed,
            )
            VerticalSpacer(size = SpacingLarge)
        }

        if (membership.isNotEmpty()) {
            item { VerticalSpacer(size = listHeaderSpacing * COLLAPSED_MEMBERSHIP_TITLE_MULTIPLIER) }

            item {
                Column {
                    SixflagsText.Body(
                        modifier = Modifier.tag(HEADER_SUBTITLE),
                        text = stringResource(id = R.string.BuyPass_Memberships_Title).uppercase(),
                        letterSpacing = LetterSpacingTwentyPercent,
                        textColor = ColorPrimary,
                    )
                }
                VerticalSpacer(size = SpacingLarge)
            }

            item { VerticalSpacer(size = listHeaderSpacing * COLLAPSED_MEMBERSHIP_CARD_MULTIPLIER) }
        }

        itemsIndexed(membership) { index, pass ->
            PassProductCard(
                modifier = Modifier,
                pass = pass,
                onClick = { onCardClicked(passes.size + MEMBERSHIP_EXTRA_ITEM + index) },
                onBenefitsClicked = { onBenefitsClicked(pass.id) },
                onBuyClicked = { onBuyClicked(pass.id, pass.purchaseUrl) },
                isCollapsed = isCollapsed,
            )
            VerticalSpacer(size = SpacingLarge)
        }
    }
}

@Suppress("LongMethod", "MagicNumber")
@Composable
private fun PassProductCard(
    modifier: Modifier = Modifier,
    pass: PassProductUiModel,
    onClick: () -> Unit,
    onBenefitsClicked: () -> Unit,
    onBuyClicked: () -> Unit,
    isCollapsed: Boolean,
) {
    BuyPassCard(
        modifier = modifier.tag(PASS_CARD),
        parkId = pass.parkId,
        passColor = pass.passColor,
        contentPadding = PaddingValues(SpacingLarge),
        onClick = onClick,
        content = {
            ConstraintLayout(
                modifier = Modifier.fillMaxSize(),
            ) {
                val (stampImage, logo, passName) = createRefs()
                val topGuideline = createGuidelineFromTop(0.85F)
                if (pass.isAllParksPassport) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_stamp_all_park_passport),
                        contentDescription = null,
                        modifier = Modifier
                            .size(IconXXLarge)
                            .offset(x = SpacingXXXXXSmall)
                            .constrainAs(stampImage) {
                                top.linkTo(parent.top)
                                end.linkTo(parent.end)
                            },
                    )
                }

                Image(
                    painter = painterResource(id = R.drawable.ic_logo_six_flags_shadow),
                    contentDescription = null,
                    modifier = Modifier
                        .aspectRatio(0.95f)
                        .offset(x = SpacingXSmall)
                        .constrainAs(logo) {
                            bottom.linkTo(topGuideline)
                            start.linkTo(parent.start)
                        },
                )

                SixflagsText.Body(
                    modifier = Modifier
                        .offset(x = SpacingXSmall)
                        .constrainAs(passName) {
                            bottom.linkTo(parent.bottom, margin = SpacingLarge)
                            start.linkTo(parent.start)
                        },
                    text = pass.title.uppercase(),
                    textColor = White,
                    textSize = TextSizeMedium,
                    textStyle = TextStyle(
                        shadow = Shadow(
                            color = Color.Black,
                            offset = Offset(4.0f, 4.0f),
                            blurRadius = 2f,
                        ),
                    ),
                )
            }
        },
        footerContent = {
            if (isCollapsed.not()) {
                Column(
                    modifier = Modifier.padding(PaddingValues(SpacingLarge)),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    pass.footerText?.takeIf { it.isNotBlank() }?.let {
                        SixflagsText.Body(
                            modifier = Modifier.padding(PaddingDefault),
                            text = it,
                            textAlign = TextAlign.Center,
                            textColor = ColorTextBlueMagenta,
                        )

                        VerticalSpacer(size = SpacingXXSmall)
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround,
                        verticalAlignment = CenterVertically,
                    ) {
                        BenefitsButton {
                            onBenefitsClicked()
                        }

                        SixflagsButton.Primary(
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                            contentPadding = PaddingValues(horizontal = Dimens.SpacingXXXXLarge),
                            text = stringResource(id = R.string.BuyPass_Buy_Now_Label),
                            onClick = onBuyClicked,
                        )
                    }
                }
            }
        },
    )
}

@Composable
private fun BenefitsButton(
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(PERCENT_HALF))
            .background(White.copy(alpha = ALPHA_10))
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingNormal, vertical = SpacingXXSmall)
            .tag(PASS_BENEFITS_CTA),
        horizontalArrangement = Center,
        verticalAlignment = CenterVertically,
    ) {
        SixflagsText.Button(
            text = stringResource(id = R.string.BuyPass_PassCard_ActionText),
            textColor = PrimaryNavyBlue,
            textSize = TextSizeMedium,
            textStyle = SixFlagsTypography.button,
        )
        Icon(
            painter = painterResource(id = R.drawable.ic_carret_right),
            contentDescription = null,
            tint = PrimaryNavyBlue,
        )
    }
}

@Composable
private fun BuyPassesHeader(parkName: String, totalParks: Int) {
    Column {
        SixflagsText.H6(
            modifier = Modifier.tag(HEADER_SUBTITLE),
            text = parkName.uppercase(),
            letterSpacing = LetterSpacingTwentyPercent,
            textColor = ColorPrimary,
        )
        VerticalSpacer(Dimens.PaddingHalf)
        SixflagsText.H4(
            modifier = Modifier.tag(HEADER_TITLE),
            text = stringResource(id = R.string.BuyPass_Header_Text),
            textColor = ColorPrimary,
        )
        VerticalSpacer(size = SpacingLarge)
        if (parkName.isBlank().not() && totalParks > 0) {
            SixflagsText.Body(
                modifier = Modifier.tag(HEADER_SUBTITLE),
                text = stringResource(id = R.string.BuyPass_Passes_Title).uppercase(),
                letterSpacing = LetterSpacingTwentyPercent,
                textColor = ColorPrimary,
            )
            VerticalSpacer(size = SpacingLarge)
        }
    }
}

@Preview
@Composable
private fun NewBuyPassesScreen_Preview() {
    val pass = PassProductUiModel(
        id = "1",
        parkId = 0,
        title = "2025 Gold Pass",
        priceCaptionTexts = listOf(
            PassCaptionText(text = "$69.99", Style.BOLD),
            PassCaptionText(text = "of $7.99/month", Style.NORMAL),
        ),
        description = "Unlimited visits to Six Flags Discovery Kingdom through labor day",
        prePriceCaption = null,
        priceText = "$7.99",
        includeMonthSuffix = true,
        postPriceCaption = "*after $42.05 initial payment, or a total of $69.99",
        passColor = PassColorUiModel.SILVER,
        benefits = emptyList(),
        accessoId = "",
        purchaseUrl = "",
        showSaveMoreCTA = false,
        isAllParksPassport = true,
        footerText = "Includes all active memberships purchased prior to August 14, 2024",
    )
    val state = BuyPassState(
        passes = listOf(pass),
        inProgress = false,
        error = null,
        memberships = listOf(pass),
        parkName = "Six flags great adventure".uppercase(),
    )
    BuyPassScreenContent(state, {}, {}, {}, { _, _ -> })
}
