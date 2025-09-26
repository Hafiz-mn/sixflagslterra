package com.sixflags.android.passes.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomEnd
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.Filler
import com.sixflags.android.core.ui.components.GeneralStatusContainer
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SimpleRowItemCard
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ErrorTooltip
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.ImmutableList
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.ZERO
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.BottomNavigationHeight
import com.sixflags.android.core.ui.theme.Dimens.CouponListItemMaxHeight
import com.sixflags.android.core.ui.theme.Dimens.CouponTypeHeaderGraphicSize
import com.sixflags.android.core.ui.theme.Dimens.PaddingScreen
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TwoDp
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.PastelNavy
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryDarkest
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.passes.R
import com.sixflags.android.passes.components.FloatingBackButton
import com.sixflags.android.passes.utils.asColor
import com.sixflags.kmp.passes.presentation.coupons.CouponsViewModel
import com.sixflags.kmp.passes.presentation.coupons.model.CouponUiModel
import com.sixflags.kmp.passes.presentation.coupons.model.CouponsAction
import com.sixflags.kmp.passes.presentation.coupons.model.CouponsState
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ADMISSIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.ATTRACTIONS
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.DINING
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.GAMES
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.OTHER
import com.sixflags.kmp.passes.presentation.model.CouponTypeUiModel.RETAIL

@Composable
fun CouponsScreen(
    viewModel: CouponsViewModel,
    navigateToCouponDetails: (
        couponCode: String,
        type: CouponTypeUiModel,
        mediaNumber: String,
        excludeBarcode: Boolean,
        isRedeemed: Boolean,
    ) -> Unit,
    navigateBack: () -> Unit,
) {
    setStatusBarColors(isDarkIcons = true)

    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    CouponsScreenContent(
        state = state,
        navigateToCouponDetails = { couponCode, excludeBarcode, isRedeemed ->
            navigateToCouponDetails(couponCode, state.couponType!!, state.mediaNumber, excludeBarcode, isRedeemed)
        },
        navigateBack = navigateBack,
        refresh = { viewModel.onViewAction(CouponsAction.Refresh) },
    )
}

@Suppress("LongMethod")
@Composable
private fun CouponsScreenContent(
    state: CouponsState,
    navigateToCouponDetails: (couponCode: String, excludeBarcode: Boolean, isRedeemed: Boolean) -> Unit,
    navigateBack: () -> Unit,
    refresh: () -> Unit,
) {
    val listState = rememberLazyListState()
    val showAltBackButton by remember {
        derivedStateOf {
            listState.firstVisibleItemScrollOffset > SCROLL_OFFSET ||
                listState.firstVisibleItemIndex > ZERO
        }
    }
    Screen(
        backgroundColor = ColorPrimary,
    ) {
        if (state.inProgress) {
            LoadingWidget(
                titleText = state.titleText,
                navigateBack = navigateBack,
                couponType = state.couponType,
            )
        } else {
            if (state.errorMessage.isNullOrEmpty()) {
                if (state.coupons.isEmpty()) {
                    EmptyWidget(
                        titleText = state.titleText,
                        navigateBack = navigateBack,
                        couponType = state.couponType,
                        errorMessage = state.errorMessage,
                        onRefresh = refresh,
                    )
                } else {
                    CouponsList(
                        listState = listState,
                        titleText = state.titleText,
                        navigateBack = navigateBack,
                        couponType = state.couponType,
                        coupons = state.coupons.toImmutableList(),
                        navigateToCouponDetails = navigateToCouponDetails,
                    )
                    AnimatedVisibility(
                        visible = showAltBackButton,
                        enter = fadeIn() + scaleIn(),
                        exit = fadeOut() + scaleOut(),
                    ) {
                        FloatingBackButton(
                            modifier =
                            Modifier.padding(
                                start = SpacingLarge,
                                top = SpacingXXXLarge,
                            ),
                            backgroundColor = ColorPrimary,
                            foregroundColor = White,
                            onClick = navigateBack,
                        )
                    }
                }
            } else {
                ErrorWidget(
                    titleText = state.titleText,
                    navigateBack = navigateBack,
                    couponType = state.couponType,
                    errorMessage = state.errorMessage.orEmpty(),
                    onRefresh = refresh,
                )
            }
        }
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
private fun ErrorWidget(
    titleText: String,
    navigateBack: () -> Unit,
    couponType: CouponTypeUiModel?,
    errorMessage: String?,
    onRefresh: () -> Unit,
) {
    return Column(
        modifier =
        Modifier
            .background(White)
            .fillMaxSize()
            .padding(top = SpacingLarge),
    ) {
        Header(
            captionText = stringResource(id = R.string.Coupons_SpecialOffers_Label),
            titleText = titleText,
            navigateBack = navigateBack,
            backgroundColor = couponType.asColor(),
            graphic = getHeaderGraphic(couponType),
        )
        VerticalSpacer(SpacingLarge)
        GeneralStatusContainer(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            title = R.string.Coupons_Explanation_Banner_Header,
            text = R.string.Coupons_Explanation_Banner_Content,
            onClick = {},
        )
        VerticalSpacer(SpacingLarge)
        ErrorTooltip(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            text = stringResource(id = R.string.PassBenefits_Offers_Error_Message),
            onRetry = onRefresh,
        )
    }
}

@Composable
private fun LoadingWidget(
    titleText: String,
    navigateBack: () -> Unit,
    couponType: CouponTypeUiModel?,
) {
    return Column {
        Header(
            captionText = stringResource(id = R.string.Coupons_SpecialOffers_Label),
            titleText = titleText,
            navigateBack = navigateBack,
            backgroundColor = couponType.asColor(),
            graphic = getHeaderGraphic(couponType),
        )
        Box(
            modifier =
            Modifier
                .weight(ONE)
                .fillMaxSize()
                .clip(
                    RoundedCornerShape(RadiusLarge),
                )
                .background(White),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center),
            )
        }
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
private fun EmptyWidget(
    titleText: String,
    navigateBack: () -> Unit,
    couponType: CouponTypeUiModel?,
    errorMessage: String?,
    onRefresh: () -> Unit,
) {
    return Column(
        modifier = Modifier.background(White),
    ) {
        Box(
            modifier =
            Modifier
                .weight(ONE)
                .fillMaxSize()
                .background(White),
        ) {
            Header(
                captionText = stringResource(id = R.string.Coupons_SpecialOffers_Label),
                titleText = titleText,
                navigateBack = navigateBack,
                backgroundColor = couponType.asColor(),
                graphic = getHeaderGraphic(couponType),
            )
            Column(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                SixflagsText.H5(
                    modifier =
                    Modifier.padding(
                        start = SpacingLarge,
                        end = SpacingLarge,
                    ),
                    text = stringResource(id = R.string.PassBenefits_Offers_Empty_State_Header),
                )
                SixflagsText.Body(
                    modifier =
                    Modifier.padding(
                        start = SpacingLarge,
                        end = SpacingLarge,
                    ),
                    textColor = Tertiary,
                    textSize = Dimens.TextSizeMedium,
                    text = stringResource(id = R.string.PassBenefits_Offers_Empty_State_Content),
                )
                VerticalSpacer(size = SpacingNormal)
                SixflagsButton.Secondary(
                    onClick = onRefresh,
                    text = stringResource(id = R.string.General_Refresh),
                )
            }
        }
    }
}

@Composable
private fun CouponsList(
    listState: LazyListState,
    titleText: String,
    navigateBack: () -> Unit,
    couponType: CouponTypeUiModel?,
    coupons: ImmutableList<CouponUiModel?>,
    navigateToCouponDetails: (couponCode: String, excludeBarcode: Boolean, isRedeemed: Boolean) -> Unit,
) {
    Column {
        LazyColumn(
            state = listState,
        ) {
            item {
                Header(
                    captionText = stringResource(id = R.string.Coupons_SpecialOffers_Label),
                    titleText = titleText,
                    navigateBack = navigateBack,
                    backgroundColor = couponType.asColor(),
                    graphic = getHeaderGraphic(couponType),
                )
            }

            item {
                CouponsListTopCornersWidget()
            }

            item {
                GeneralStatusContainer(
                    modifier =
                    Modifier
                        .background(White)
                        .padding(horizontal = SpacingLarge, vertical = SpacingLarge),
                    title = R.string.Coupons_Explanation_Banner_Header,
                    text = R.string.Coupons_Explanation_Banner_Content,
                    onClick = {},
                )
            }

            items(coupons) { coupon ->
                if (coupon != null) {
                    CouponItemsWidget(
                        coupon = coupon,
                        navigateToCouponDetails = navigateToCouponDetails,
                    )
                }
            }

            item {
                CouponsListBottomWhiteBox()
            }
        }
        Filler()
    }
}

@Composable
private fun CouponsListTopCornersWidget() {
    Box(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(SpacingLarge)
            .clip(
                RoundedCornerShape(
                    topStart = RadiusLarge,
                    topEnd = RadiusLarge,
                    bottomEnd = Zero,
                    bottomStart = Zero,
                ),
            )
            .background(White),
    )
}

@Composable
private fun CouponItemsWidget(
    coupon: CouponUiModel,
    navigateToCouponDetails: (couponCode: String, excludeBarcode: Boolean, isRedeemed: Boolean) -> Unit,
) {
    Box(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(CouponListItemMaxHeight + SpacingXXXSmall)
            .background(White),
    ) {
        SimpleRowItemCard(
            modifier =
            Modifier
                .height(CouponListItemMaxHeight)
                .padding(horizontal = PaddingScreen),
            titleText = coupon.name,
            titleTextColor = SecondaryDarkBlue,
            descriptionText = coupon.remainingText,
            descriptionTwoText = coupon.validityText,
            expirationDayWarning = coupon.expirationDayWarning,
            descriptionTextColor = if (coupon.expirationDayWarning) TertiaryDarkest else Tertiary,
            endContent = {
                Icon(
                    painter = painterResource(id = R.drawable.ic_carret_right),
                    contentDescription = null,
                    tint = SecondaryDarkBlue,
                )
            },
            onClick = { navigateToCouponDetails(coupon.code, coupon.excludeBarcode, coupon.isRedeemed) },
            redeemableText = stringResource(id = R.string.Coupons_Redeemed_Label),
            isRedeemable = coupon.isRedeemed,
        )
    }
}

@Composable
private fun CouponsListBottomWhiteBox() {
    Box(
        modifier =
        Modifier
            .fillMaxWidth()
            .height(SpacingLarge + BottomNavigationHeight)
            .background(White),
    )
}

private fun getHeaderGraphic(couponType: CouponTypeUiModel?): Int {
    return when (couponType) {
        ADMISSIONS -> R.drawable.illu_admissions_header
        ATTRACTIONS -> R.drawable.illu_attractions_header
        DINING -> R.drawable.illu_dining_header
        GAMES -> R.drawable.illu_games_header
        RETAIL -> R.drawable.illu_retail_header
        OTHER -> R.drawable.illu_other_header
        else -> R.drawable.illu_admissions_header
    }
}

@Composable
private fun Header(
    modifier: Modifier = Modifier,
    captionText: String,
    titleText: String,
    backgroundColor: Color,
    graphic: Int,
    navigateBack: () -> Unit,
) {
    Box(
        modifier =
        modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = SpacingLarge, bottomEnd = SpacingLarge))
            .background(backgroundColor)
            .padding(top = StatusBarHeight + SpacingXXXSmall),
    ) {
        Column(
            modifier = modifier.fillMaxWidth(),
        ) {
            Row(
                modifier =
                modifier
                    .fillMaxWidth()
                    .padding(start = SpacingXXXXSmall),
            ) {
                IconButton(onClick = navigateBack) {
                    Icon(
                        painterResource(id = R.drawable.ic_back),
                        contentDescription = stringResource(id = R.string.General_Back_ContentDesc),
                        tint = PrimaryNavyBlue,
                    )
                }
            }

            Column(
                modifier =
                modifier
                    .fillMaxWidth()
                    .padding(SpacingLarge),
            ) {
                Row(modifier = modifier.fillMaxWidth()) {
                    Column {
                        SixflagsText.BodySemiBold(
                            text = captionText,
                            textColor = PrimaryNavyBlue,
                        )
                        VerticalSpacer(TwoDp)
                        SixflagsText.H4(
                            text = titleText,
                            textColor = PrimaryNavyBlue,
                        )
                    }
                }
            }
        }

        Image(
            painter = painterResource(id = graphic),
            contentDescription = null,
            modifier =
            modifier
                .align(BottomEnd)
                .size(CouponTypeHeaderGraphicSize),
        )
    }
}

@Preview
@Composable
private fun Header_Preview() {
    Header(
        captionText = "Special Offers",
        titleText = "Admissions",
        navigateBack = {},
        backgroundColor = PastelNavy,
        graphic = R.drawable.illu_admissions_header,
    )
}

@Preview
@Composable
private fun EmptyWidget_Preview() {
    EmptyWidget(
        titleText = "Special Offers",
        navigateBack = {},
        couponType = ADMISSIONS,
        errorMessage = null,
        onRefresh = {},
    )
}

private const val SCROLL_OFFSET = 200
