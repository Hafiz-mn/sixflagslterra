package com.sixflags.android.passes.screens

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.wrapContentSize
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.TopStart
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale.Companion.Crop
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.GeneralStatusContainer
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.PillButton
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PARALLAX_SCROLL_OFFSET
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_30
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_80
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.modifiers.shimmerBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.BottomNavigationHeight
import com.sixflags.android.core.ui.theme.Dimens.CouponDetailHeroHeight
import com.sixflags.android.core.ui.theme.Dimens.IconXSmall
import com.sixflags.android.core.ui.theme.Dimens.LoadingCaptionTextHeight
import com.sixflags.android.core.ui.theme.Dimens.LoadingTitleTextHeight
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.HtmlTextView
import com.sixflags.android.passes.utils.asColor
import com.sixflags.android.passes.utils.asTextColor
import com.sixflags.android.passes.utils.toDrawableRes
import com.sixflags.kmp.passes.presentation.coupons.CouponDetailsViewModel
import com.sixflags.kmp.passes.presentation.coupons.model.CouponDetailState
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ADMISSIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ATTRACTIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.DINING
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.GAMES
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.OTHER
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.RETAIL
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

@Composable
fun CouponDetailScreen(
    viewModel: CouponDetailsViewModel,
    navigateBack: () -> Unit,
    shouldShowBarcode: Boolean,
    isRedeemedCoupon: Boolean,
) {
    val coroutineScope = rememberCoroutineScope()
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val listState = rememberLazyListState()
    val darkStatusIcons by remember { derivedStateOf { listState.firstVisibleItemIndex > 0 } }
    val firstItemVisible by remember {
        derivedStateOf {
            listState.firstVisibleItemIndex == 0
        }
    }

    setStatusBarColors(isDarkIcons = darkStatusIcons)

    CouponDetailScreenContent(
        listState = listState,
        state = state,
        navigateBack = navigateBack,
        shouldShowBarcode = shouldShowBarcode,
        isRedeemedCoupon = isRedeemedCoupon,
        coroutineScope = coroutineScope,
        firstItemVisible = firstItemVisible,
    )
}

@Composable
private fun CouponDetailScreenContent(
    listState: LazyListState,
    shouldShowBarcode: Boolean,
    state: CouponDetailState,
    navigateBack: () -> Unit,
    isRedeemedCoupon: Boolean,
    coroutineScope: CoroutineScope,
    firstItemVisible: Boolean,
) {
    val heroTranslation by remember {
        derivedStateOf {
            if (listState.layoutInfo.visibleItemsInfo.isNotEmpty() &&
                listState.firstVisibleItemIndex == 0
            ) {
                listState.firstVisibleItemScrollOffset * PARALLAX_SCROLL_OFFSET
            } else {
                ZERO
            }
        }
    }
    Screen {
        Column(modifier = Modifier.fillMaxSize()) {
            LazyColumn(
                state = listState,
            ) {
                item {
                    HeroBanner(
                        modifier =
                        Modifier.graphicsLayer {
                            translationY = heroTranslation
                        },
                        couponType = state.type,
                    )
                }
                item {
                    SheetContent(
                        state = state,
                        shouldShowBarcode = shouldShowBarcode,
                        isRedeemedCoupon = isRedeemedCoupon,
                    )
                }
            }
            Filler()
        }

        RoundedIconButton(
            modifier =
            Modifier
                .padding(
                    start = SpacingLarge,
                    top = StatusBarHeight + SpacingLarge,
                )
                .align(TopStart),
            iconRes = R.drawable.ic_back,
            onClick = navigateBack,
            backgroundColor = White,
            iconTint = ColorPrimary,
        )
        if (firstItemVisible && !isRedeemedCoupon && shouldShowBarcode) {
            Box(
                modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(bottom = SpacingNormal + BottomNavigationHeight)
                    .align(
                        BottomCenter,
                    ),
                contentAlignment = BottomCenter,
            ) {
                SixflagsButton.Primary(
                    modifier = Modifier.align(BottomCenter),
                    onClick = {
                        coroutineScope.launch {
                            listState.animateScrollToItem(index = listState.layoutInfo.totalItemsCount)
                        }
                    },
                    text = stringResource(id = R.string.Coupons_Redeem_Label),
                )
            }
        }
    }
}

@Composable
private fun HeroBanner(
    modifier: Modifier = Modifier,
    couponType: CouponTypeUiModel,
) {
    Image(
        modifier =
        modifier
            .fillMaxWidth()
            .height(CouponDetailHeroHeight),
        painter = painterResource(id = couponType.toHeroImageRes()),
        contentDescription = null,
        contentScale = Crop,
    )
}

@Composable
private fun SheetContent(
    modifier: Modifier = Modifier,
    state: CouponDetailState,
    shouldShowBarcode: Boolean,
    isRedeemedCoupon: Boolean,
) {
    Column(
        modifier =
        modifier
            .clip(RoundedCornerShape(topStart = RadiusLarge, topEnd = RadiusLarge))
            .background(White)
            .padding(
                start = SpacingLarge,
                top = SpacingLarge,
                end = SpacingLarge,
                bottom = SpacingNormal + BottomNavigationHeight,
            )
            .fillMaxSize(),
    ) {
        AnimatedVisibility(
            visible = state.inProgress,
            exit = fadeOut(animationSpec = tween(0)),
        ) {
            LoadingContent()
        }
        AnimatedVisibility(
            visible = !state.inProgress,
            enter = fadeIn(),
        ) {
            CouponContent(state = state, shouldShowBarcode = shouldShowBarcode, isRedeemedCoupon = isRedeemedCoupon)
        }
        Filler()
    }
}

@Composable
private fun CouponContent(
    state: CouponDetailState,
    shouldShowBarcode: Boolean,
    isRedeemedCoupon: Boolean,
) {
    Column {
        PillButton(
            backgroundColor = state.type.asColor(),
        ) {
            Image(
                modifier = Modifier.size(IconXSmall),
                painter = painterResource(id = state.type.toDrawableRes()),
                contentDescription = null,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.BodySemiBold(
                text = state.pillText,
                textColor = state.type.asTextColor(),
            )
        }
        VerticalSpacer(size = SpacingLarge)
        SixflagsText.H4(text = state.headerText)
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.Body(
            text = state.captionText,
            textSize = TextSizeSmall,
            textColor = Tertiary,
        )
        VerticalSpacer(size = SpacingLarge)
        SixflagsText.BodySemiBold(
            text = state.titleText,
            textSize = TextSizeMedium,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        HtmlTextView(
            htmlText = state.bodyText,
            modifier = Modifier.wrapContentSize(),
        )
        VerticalSpacer(size = SpacingXXXSmall)
        if (shouldShowBarcode && !isRedeemedCoupon) {
            GeneralStatusContainer(
                title = R.string.Coupons_Explanation_Banner_Header,
                text = R.string.Coupons_Explanation_Banner_Content,
                shouldShowBarcode = true,
                barcodeMediaNumber = state.mediaNumber,
                onClick = {},
            )
        }
    }
}

@Composable
private fun LoadingContent() {
    val shape = RoundedCornerShape(PERCENT_HALF)
    Column {
        Box(
            modifier =
            Modifier
                .fillMaxWidth(PERCENT_30)
                .height(LoadingCaptionTextHeight)
                .shimmerBackground(shape),
        )
        VerticalSpacer(size = SpacingLarge)
        Box(
            modifier =
            Modifier
                .fillMaxWidth(PERCENT_80)
                .height(LoadingTitleTextHeight)
                .shimmerBackground(shape),
        )
        VerticalSpacer(size = SpacingLarge)
        Box(
            modifier =
            Modifier
                .fillMaxWidth(PERCENT_80)
                .height(LoadingTitleTextHeight)
                .shimmerBackground(shape),
        )
    }
}

@Preview
@Composable
private fun SheetContent_Preview() {
    val state =
        CouponDetailState.initState().copy(
            pillText = "Admissions",
            type = ADMISSIONS,
            headerText = "Admission Coupon",
            captionText = "For your every visit",
            titleText = "You get unlimited fountain soft drink refills every time you visit the park!",
            bodyText = "Lorem ipsum",
        )
    SheetContent(state = state, shouldShowBarcode = true, isRedeemedCoupon = false)
}

@DrawableRes
private fun CouponTypeUiModel.toHeroImageRes(): Int {
    return when (this) {
        ADMISSIONS -> R.drawable.img_admission_coupon
        ATTRACTIONS -> R.drawable.img_attraction_coupon
        DINING -> R.drawable.img_dining_coupon
        GAMES -> R.drawable.img_games_coupon
        RETAIL -> R.drawable.img_retail_coupon
        OTHER -> R.drawable.img_admission_coupon
    }
}
