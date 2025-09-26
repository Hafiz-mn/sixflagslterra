package com.sixflags.android.features.dining.screens

import android.app.Activity
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.Orientation.Vertical
import androidx.compose.foundation.gestures.scrollable
import androidx.compose.foundation.layout.Arrangement.Center
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.google.android.play.core.review.ReviewInfo
import com.google.android.play.core.review.ReviewManager
import com.google.android.play.core.review.ReviewManagerFactory
import com.sixflags.android.core.ui.components.ColumnDivider
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXLarge
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.core.ui.theme.setStatusBarColors
import com.sixflags.android.dining.R
import com.sixflags.android.features.dining.components.OrderTotalWidget
import com.sixflags.kmp.dining.presentation.model.BagTotalState
import com.sixflags.kmp.dining.presentation.model.OrderTotalUiModel
import com.sixflags.kmp.dining.presentation.orderresult.FoodOrderResultViewModel
import com.sixflags.kmp.dining.presentation.orderresult.model.FoodOrderResultAction.StartWayFinding
import com.sixflags.kmp.dining.presentation.orderresult.model.FoodOrderResultState
import com.sixflags.kmp.utils.UiTags.Checkout.GET_DIRECTIONS
import com.sixflags.kmp.utils.UiTags.Checkout.ORDER_NUMBER
import com.sixflags.kmp.utils.UiTags.Checkout.VIEW_ORDER
import com.sixflags.kmp.utils.UiTags.Common.CLOSE_BUTTON
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE

@Composable
fun FoodOrderResultScreen(
    viewModel: FoodOrderResultViewModel,
    navigateToMap: () -> Unit,
    closeScreen: () -> Unit,
    navigateToDetail: (orderId: String) -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    val localContext = LocalContext.current

    val reviewManager =
        remember {
            ReviewManagerFactory.create(localContext)
        }

    val reviewInfo = rememberReviewTask(reviewManager)

    LaunchedEffect(key1 = reviewInfo) {
        if (!state.isError) {
            reviewInfo?.let {
                reviewManager.launchReviewFlow(localContext as Activity, reviewInfo)
            }
        }
    }

    setStatusBarColors(isDarkIcons = true)
    FoodOrderResultScreenContent(
        state = state,
        startWayFinding = {
            viewModel.onViewAction(StartWayFinding)
            navigateToMap()
        },
        openOrderDetail = navigateToDetail,
        contactUs = {}, // TODO: Implement contact us screens / flows
        onClose = closeScreen,
    )
}

@Suppress("detekt:UnusedParameter")
@Composable
private fun FoodOrderResultScreenContent(
    state: FoodOrderResultState,
    startWayFinding: () -> Unit,
    openOrderDetail: (orderId: String) -> Unit,
    contactUs: () -> Unit,
    onClose: () -> Unit,
) {
    Screen(backgroundColor = White) {
        Column(
            modifier =
            Modifier
                .fillMaxSize()
                .scrollable(rememberScrollState(), orientation = Vertical)
                .padding(
                    start = SpacingLarge,
                    end = SpacingLarge,
                    top = StatusBarHeight + SpacingLarge,
                    bottom = NavigationBarHeight + SpacingLarge,
                ),
            horizontalAlignment = CenterHorizontally,
        ) {
            OrderHeader(
                restaurantName = state.restaurantName,
                title = state.headerText,
                onClose = onClose,
            )
            if (state.isError) {
                ErrorContent(
                    modifier = Modifier.weight(ONE),
                    errorMessage = state.error.orEmpty(),
                )
            } else {
                VerticalSpacer(SpacingXXXLarge)
                OrderConfirmationBox(orderId = state.orderNumber)
                ColumnDivider()
                OrderTotalWidget(orderTotalUiModel = state.orderTotals)
                VerticalSpacer(weight = ONE)
            }
            ActionsContainer(
                state = state,
                onPrimaryAction = {
                    if (!state.isError) startWayFinding()
                },
                onSecondaryAction = { openOrderDetail(state.orderId) },
            )
        }
    }
}

@Composable
private fun OrderHeader(
    restaurantName: String,
    title: String,
    onClose: () -> Unit,
) {
    Row {
        HorizontalSpacer(weight = ONE)
        RoundedIconButton(
            modifier = Modifier.tag(CLOSE_BUTTON),
            iconRes = R.drawable.ic_close,
            onClick = onClose,
            iconTint = PrimaryNavyBlue,
            backgroundColor = White,
        )
    }
    VerticalSpacer(SpacingNormal)
    SixflagsText.Body(
        modifier = Modifier.tag(HEADER_SUBTITLE),
        text = restaurantName,
        textColor = Tertiary,
    )
    SixflagsText.H5(
        modifier = Modifier.tag(HEADER_TITLE),
        text = title,
    )
}

@Composable
private fun OrderConfirmationBox(orderId: String) {
    Box {
        Column(
            modifier =
            Modifier
                .padding(vertical = SpacingXXLarge)
                .background(
                    color = TertiaryLight,
                    shape = RoundedCornerShape(RadiusLarge),
                ).padding(SpacingXXXXXLarge)
                .fillMaxWidth(),
            horizontalAlignment = CenterHorizontally,
        ) {
            SixflagsText.Body(
                text = stringResource(id = R.string.FoodOrderResult_OrderNumber_Label),
                textColor = Tertiary,
            )
            SixflagsText.H5(
                modifier = Modifier.tag(ORDER_NUMBER),
                text = orderId,
            )
        }
        Image(
            modifier = Modifier.align(Alignment.TopCenter),
            painter = painterResource(id = R.drawable.ic_checkmark),
            contentDescription = null,
        )
    }
}

@Composable
private fun ActionsContainer(
    state: FoodOrderResultState,
    onPrimaryAction: () -> Unit,
    onSecondaryAction: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxWidth(),
        contentAlignment = BottomCenter,
    ) {
        Column {
            if (state.showSecondaryCTA) {
                SixflagsButton.Secondary(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .tag(VIEW_ORDER),
                    text = state.secondaryCTAText,
                    onClick = onSecondaryAction,
                )
                VerticalSpacer(Dimens.SpacingXXXSmall)
            }
            if (state.primaryCTAText.isNotEmpty()) {
                SixflagsButton.Primary(
                    modifier =
                    Modifier
                        .fillMaxWidth()
                        .tag(GET_DIRECTIONS),
                    text = state.primaryCTAText,
                    leadingIcon = if (!state.isError) R.drawable.ic_get_directions else null,
                    onClick = onPrimaryAction,
                )
            }
        }
    }
}

@Composable
fun rememberReviewTask(reviewManager: ReviewManager): ReviewInfo? {
    var reviewInfo: ReviewInfo? by remember {
        mutableStateOf(null)
    }
    reviewManager.requestReviewFlow().addOnCompleteListener {
        if (it.isSuccessful) {
            reviewInfo = it.result
        }
    }
    return reviewInfo
}

@Composable
private fun ErrorContent(
    modifier: Modifier = Modifier,
    errorMessage: String,
) {
    Column(
        modifier = modifier,
        verticalArrangement = Center,
        horizontalAlignment = CenterHorizontally,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_alert),
            contentDescription = null,
            tint = Tertiary,
        )
        VerticalSpacer(size = SpacingNormal)
        SixflagsText.H5(
            text = stringResource(id = R.string.General_Error),
            textAlign = TextAlign.Center,
        )
        VerticalSpacer(size = Dimens.SpacingXXXXXSmall)
        SixflagsText.Body(
            text = errorMessage,
            textAlign = TextAlign.Center,
            textColor = Tertiary,
        )
    }
}

@Preview
@Composable
private fun OrderConfirmationScreenContent_Success_Preview() {
    val state =
        FoodOrderResultState(
            inProgress = false,
            restaurantName = "All American Cafe",
            headerText = "Order Success",
            primaryCTAText = "Get Directions",
            secondaryCTAText = "View My Order",
            orderId = "131918f4813f34-f341f93-41f8314f3-4f",
            orderNumber = "CASA1234",
            totals =
            BagTotalState(
                inProgress = false,
                error = null,
                itemTotal = "$35.86",
                taxTotal = "$2.03",
                discount = "-$10.00",
                total = "$27.89",
            ),
            error = null,
            showSecondaryCTA = true,
            orderTotals =
            OrderTotalUiModel(
                inProgress = false,
                error = null,
                lines = emptyList(),
                grandTotalText = "$37.89",
            ),
        )
    FoodOrderResultScreenContent(state, {}, {}, {}, {})
}

@Preview
@Composable
private fun OrderConfirmationScreenContent_Fail_Preview() {
    val state =
        FoodOrderResultState(
            inProgress = false,
            restaurantName = "All American Cafe",
            headerText = "Order Success",
            primaryCTAText = "Contact Us",
            secondaryCTAText = "",
            orderId = "131918f4813f34-f341f93-41f8314f3-4f",
            orderNumber = "CASA1234",
            totals =
            BagTotalState(
                inProgress = false,
                error = null,
                itemTotal = "",
                taxTotal = "",
                discount = "",
                total = "",
            ),
            error = "You may have been charged",
            showSecondaryCTA = false,
            orderTotals =
            OrderTotalUiModel(
                inProgress = false,
                error = null,
                lines = emptyList(),
                grandTotalText = "",
            ),
        )
    FoodOrderResultScreenContent(state, {}, {}, {}, {})
}
