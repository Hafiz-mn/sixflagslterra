package com.sixflags.android.passes.screens

import android.content.Context
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.BlendMode.Companion.DstIn
import androidx.compose.ui.graphics.Brush.Companion.verticalGradient
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration.Companion.LineThrough
import androidx.compose.ui.text.style.TextDecoration.Companion.None
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixFlagsHorizontalPagerIndicator
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_50
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_99
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.emptyImmutableList
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.IconXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.LetterSpacingTwentyPercent
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXSmall
import com.sixflags.android.core.ui.theme.Dimens.ToolbarHeightCollapsed
import com.sixflags.android.core.ui.theme.Dimens.TwoDp
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.FadeInFadeOutListGradientColors
import com.sixflags.android.core.ui.theme.FadeInListGradientColors
import com.sixflags.android.core.ui.theme.FadeOutListGradientColors
import com.sixflags.android.passes.R
import com.sixflags.android.passes.R.drawable
import com.sixflags.kmp.passes.presentation.buypass.detail.BuyPassDetailViewModel
import com.sixflags.kmp.passes.presentation.buypass.detail.model.BuyPassDetailState
import com.sixflags.kmp.passes.presentation.buypass.detail.model.GroupPassOptionUiModel
import com.sixflags.kmp.passes.presentation.buypass.model.PassProductUiModel
import com.sixflags.kmp.passes.presentation.buypass.model.ProductBenefitUiModel
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_BENEFIT_EXC
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_BENEFIT_INC
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_BENEFIT_TITLE
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_BUY_CTA
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_LEGAL_DISCLAIMER
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_SCROLL
import com.sixflags.kmp.utils.UiTags.BuyPass.PASS_START_PRICE
import com.sixflags.kmp.utils.UiTags.Common.CLOSE_BUTTON
import kotlinx.coroutines.delay
import kotlin.random.Random

@Composable
fun BuyPassDetailScreen(
    viewModel: BuyPassDetailViewModel,
    navigateBack: () -> Unit,
    openWebView: (Context, String) -> Unit,
) {
    val context = LocalContext.current
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    BuyPassDetailScreenContent(
        state = state,
        navigateBack = navigateBack,
        onBuyClick = { passId, purchaseUrl ->
            viewModel.sendBuyPassAnalyticsEvent(passId)
            openWebView(context, purchaseUrl)
        },
        onGroupPassOptionClick = { option ->
            openWebView(context, option.url)
        },
    )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun BuyPassDetailScreenContent(
    state: BuyPassDetailState,
    navigateBack: () -> Unit,
    onBuyClick: (String, String) -> Unit,
    onGroupPassOptionClick: (GroupPassOptionUiModel) -> Unit,
) {
    val pagerState = rememberPagerState { state.passes.count() }
    // Scroll to the selected page index when the state emits pages and an initIndex
    LaunchedEffect(state.initIndex, state.passes) {
        if (state.passes.isNotEmpty()) {
            // Short delay to ensure the pager has been composed before attempting to scroll
            delay(PAGE_ANIMATION_DELAY)
            pagerState.animateScrollToPage(state.initIndex)
        }
    }
    Screen {
        HorizontalPager(
            state = pagerState,
        ) { pageIndex ->
            val pass = state.passes[pageIndex]
            PassBenefitPage(
                pass = pass,
                onBuyClick = {
                    onBuyClick(pass.id, pass.purchaseUrl)
                },
                groupPassOptions = state.groupPassOptions.toImmutableList(),
                onGroupPassOptionClick = onGroupPassOptionClick,
            )
        }
        if (state.passes.count() > 1) {
            SixFlagsHorizontalPagerIndicator(
                modifier = Modifier
                    .tag(PASS_SCROLL)
                    .align(BottomCenter)
                    .navigationBarsPadding()
                    .padding(bottom = SpacingLarge),
                indicatorCount = state.passes.count(),
                pagerState = pagerState,
                activeColor = White,
            )
        }
        RoundedIconButton(
            modifier = Modifier
                .tag(CLOSE_BUTTON)
                .padding(top = StatusBarHeight + SpacingLarge, end = SpacingLarge)
                .align(TopEnd),
            iconRes = drawable.ic_close,
            iconTint = White,
            backgroundColor = Black.copy(alpha = ALPHA_50),
            onClick = navigateBack,
        )
    }
}

@Composable
private fun PassBenefitPage(
    pass: PassProductUiModel,
    groupPassOptions: ImmutableList<GroupPassOptionUiModel>,
    onBuyClick: () -> Unit,
    onGroupPassOptionClick: (GroupPassOptionUiModel) -> Unit,
) {
    val listState = rememberLazyListState()
    com.sixflags.android.core.ui.components.PassCard(
        modifier = Modifier.fillMaxSize(),
        passColor = pass.passColor,
        cornerRadius = Zero,
        contentPadding = PaddingValues(
            top = StatusBarHeight + ToolbarHeightCollapsed + SpacingXXXLarge,
            start = SpacingLarge,
            end = SpacingLarge,
            bottom = SpacingLarge,
        ),
    ) {
        SixflagsText.S4(
            text = stringResource(id = R.string.BuyPassDetail_Header_Caption).uppercase(),
            letterSpacing = LetterSpacingTwentyPercent,
            textColor = White,
            textSize = TextSizeXSmall,
        )
        SixflagsText.H4(
            modifier = Modifier.tag(PASS_BENEFIT_TITLE),
            text = pass.title,
            textColor = White,
        )
        VerticalSpacer(size = SpacingXXSmall)
        if (pass.isGroupPass()) {
            BenefitsList(
                fadeInFadeOut = false,
                isGroupPass = true,
                listState = listState,
                benefits = pass.benefits.toImmutableList(),
                groupPassOptions = groupPassOptions.toImmutableList(),
                onGroupPassOptionClick = onGroupPassOptionClick,
            )
            Filler(color = Transparent)
        } else {
            BenefitsList(
                modifier = Modifier.weight(ONE),
                fadeInFadeOut = true,
                isGroupPass = false,
                listState = listState,
                benefits = pass.benefits.toImmutableList(),
                groupPassOptions = groupPassOptions.toImmutableList(),
                onGroupPassOptionClick = onGroupPassOptionClick,
            )
        }
        ProductCardFooter(
            pass = pass,
            onBuyClick = onBuyClick,
            modifier = Modifier
                .navigationBarsPadding()
                .padding(vertical = SpacingXXXSmall),
        )
        VerticalSpacer(size = SpacingXXLarge)
    }
}

@Composable
private fun BenefitsList(
    modifier: Modifier = Modifier,
    fadeInFadeOut: Boolean,
    listState: LazyListState,
    benefits: ImmutableList<ProductBenefitUiModel>,
    isGroupPass: Boolean,
    groupPassOptions: ImmutableList<GroupPassOptionUiModel>,
    onGroupPassOptionClick: (GroupPassOptionUiModel) -> Unit,
) {
    val isMidScroll by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > FADE_IN_SCROLL_OFFSET &&
                listState.canScrollForward && listState.canScrollBackward
        }
    }

    val isAtStartOfList = listState.canScrollForward && !listState.canScrollBackward

    val isAtEndOfList = !listState.canScrollForward && listState.canScrollBackward

    val rectBrush = when {
        isAtStartOfList -> verticalGradient(FadeOutListGradientColors)
        isMidScroll -> verticalGradient(FadeInFadeOutListGradientColors)
        isAtEndOfList -> verticalGradient(FadeInListGradientColors)
        else -> verticalGradient(listOf(Black, Black))
    }

    val innerModifier = if (fadeInFadeOut) {
        modifier
            .graphicsLayer {
                alpha = PERCENT_99
            }
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = rectBrush,
                    blendMode = DstIn,
                )
            }
    } else {
        modifier
    }
    LazyColumn(
        modifier = innerModifier,
        state = listState,
        contentPadding = PaddingValues(top = SpacingXXLarge),
    ) {
        items(benefits) { benefit ->
            ProductBenefitRow(benefit = benefit)
            VerticalSpacer(size = SpacingNormal)
        }
        if (isGroupPass) {
            item {
                VerticalSpacer(SpacingXLarge)
            }
            items(groupPassOptions) { option ->
                GroupPassOptionWidget(
                    option = option,
                    onOptionClick = onGroupPassOptionClick,
                )
                VerticalSpacer(size = SpacingNormal)
            }
        }
    }
}

@Composable
private fun GroupPassOptionWidget(
    modifier: Modifier = Modifier,
    option: GroupPassOptionUiModel,
    onOptionClick: (GroupPassOptionUiModel) -> Unit,
) {
    Row(
        verticalAlignment = CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(ButtonHeight)
            .border(
                border = BorderStroke(TwoDp, White),
                shape = RoundedCornerShape(PERCENT_HALF),
            )
            .clickable { onOptionClick(option) },
        horizontalArrangement = Center,
    ) {
        SixflagsText.Body(
            text = option.title,
            textColor = White,
        )
    }
}

@Composable
private fun ProductBenefitRow(benefit: ProductBenefitUiModel) {
    Row(
        modifier = Modifier
            .tag(if (benefit.isIncluded) PASS_BENEFIT_INC else PASS_BENEFIT_EXC)
            .fillMaxWidth()
            .alpha(if (!benefit.isIncluded) ALPHA_50 else ONE),
    ) {
        Image(
            modifier = Modifier.size(IconDefault),
            painter = painterResource(
                id = if (benefit.isIncluded) drawable.ic_circle_tick else drawable.ic_circle_cancel,
            ),
            contentDescription = null,
        )
        HorizontalSpacer(size = SpacingXXXSmall)
        SixflagsText.S4(
            text = benefit.text,
            textDecoration = if (benefit.isIncluded) None else LineThrough,
            textColor = White,
        )
    }
}

@Composable
private fun ProductCardFooter(
    modifier: Modifier = Modifier,
    pass: PassProductUiModel,
    onBuyClick: () -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalArrangement = SpaceBetween,
            verticalAlignment = CenterVertically,

        ) {
            Column(modifier = Modifier.weight(1f)) {
                if (!pass.prePriceCaption.isNullOrEmpty()) {
                    SixflagsText.Body(
                        text = pass.prePriceCaption!!,
                        textColor = White,
                    )
                }
                Row(
                    modifier = Modifier.wrapContentSize(),
                ) {
                    SixflagsText.H4(
                        modifier = Modifier.tag(PASS_START_PRICE),
                        text = pass.priceText,
                        textColor = White,
                    )
                    if (pass.includeMonthSuffix) {
                        SixflagsText.H4(
                            text = stringResource(id = R.string.BuyPassDetail_PerMonth_Caption),
                            textColor = White,
                        )
                    }
                }
                if (!pass.postPriceCaption.isNullOrEmpty()) {
                    SixflagsText.S4(
                        modifier = Modifier.tag(PASS_LEGAL_DISCLAIMER),
                        text = pass.postPriceCaption!!,
                        textColor = White,
                        textSize = TextSizeSmall,
                    )
                }
            }

            if (pass.isAllParksPassport) {
                Image(
                    painter = painterResource(id = R.drawable.ic_stamp_all_park_passport),
                    contentDescription = null,
                    modifier = Modifier
                        .size(IconXXXLarge),
                )
            }
        }

        VerticalSpacer(size = SpacingXXLarge)
        if (!pass.isGroupPass()) {
            SixflagsButton.Secondary(
                modifier = Modifier
                    .fillMaxWidth()
                    .tag(PASS_BUY_CTA),
                text = stringResource(id = R.string.BuyPassDetail_Action_Text),
                onClick = onBuyClick,
            )
        }
        VerticalSpacer(size = SpacingXSmall)
    }
}

@Preview(backgroundColor = 0xFFFFFFFF, showBackground = true)
@Composable
private fun ProductBenefitRow_Preview() {
    val benefits = listOf(
        ProductBenefitUiModel(text = "One day access to Six Flags Magic Mountain", true),
        ProductBenefitUiModel(text = "General Parking", false),
    )
    Column {
        benefits.forEach {
            ProductBenefitRow(benefit = it)
        }
    }
}

@Preview(showSystemUi = true)
@Composable
private fun PassBenefitsPage_Preview() {
    val pass = PassProductUiModel(
        id = "123",
        parkId = 0,
        title = "2023 Gold Pass",
        priceCaptionTexts = emptyList(),
        description = "",
        prePriceCaption = "Starting online from",
        priceText = "$49.99",
        includeMonthSuffix = true,
        postPriceCaption = "*after $43.05 initial payment",
        passColor = com.sixflags.kmp.core.ui.model.PassColorUiModel.GOLD,
        benefits = emptyList(),
        accessoId = "",
        purchaseUrl = "",
        showSaveMoreCTA = false,
        isAllParksPassport = false,
        footerText = if (Random.nextBoolean()) {
            "All Park Passport Eligible"
        } else {
            "Includes all active memberships purchased prior to August 14, 2024"
        },
    )
    PassBenefitPage(
        pass = pass,
        onBuyClick = {},
        groupPassOptions = emptyImmutableList(),
        onGroupPassOptionClick = {},
    )
}

private const val PAGE_ANIMATION_DELAY = 100L
private const val FADE_IN_SCROLL_OFFSET = 10
