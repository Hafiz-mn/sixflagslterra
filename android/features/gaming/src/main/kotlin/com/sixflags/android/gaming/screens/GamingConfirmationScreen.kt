package com.sixflags.android.gaming.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Divider
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Alignment.Companion.TopCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.Screen
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.extensions.rememberStateWithLifecycle
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeDefault
import com.sixflags.android.core.ui.theme.Dimens.TextSizeXLarge
import com.sixflags.android.core.ui.theme.PastelGreen
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.kmp.gaming.presentation.confirmation.GamingConfirmationViewModel
import com.sixflags.kmp.gaming.presentation.confirmation.model.GamingConfirmationAction.SelectGamingReservation
import com.sixflags.kmp.gaming.presentation.confirmation.model.GamingConfirmationState

@Composable
fun GamingConfirmationScreen(
    viewModel: GamingConfirmationViewModel,
    navigateToSignup: () -> Unit,
    navigateToPasses: () -> Unit,
) {
    val state by rememberStateWithLifecycle(stateFlow = viewModel.state)
    GamingConfirmationScreenContent(
        state = state,
        navigateToSignup = navigateToSignup,
        navigateToPasses = {
            viewModel.onViewAction(SelectGamingReservation)
            navigateToPasses()
        },
    )
}

@Composable
private fun GamingConfirmationScreenContent(
    state: GamingConfirmationState,
    navigateToSignup: () -> Unit,
    navigateToPasses: () -> Unit,
) {
    Screen(
        backgroundColor = White,
    ) {
        val listState = rememberLazyListState()
        LazyColumn(
            modifier = Modifier.padding(horizontal = SpacingLarge),
            state = listState,
            contentPadding = PaddingValues(
                top = StatusBarHeight + SpacingLarge,
                bottom = NavigationBarHeight + SpacingLarge,
            ),
        ) {
            item { ConfirmedBannerWidget() }
            item { VerticalSpacer(SpacingXXLarge) }
            item { BookingDetailsColumn(modifier = Modifier.fillMaxWidth(), state = state) }
            item { VerticalSpacer(SpacingXXLarge) }
            item {
                SixflagsText.BodySemiBold(
                    text = stringResource(id = R.string.GamingConfirmation_Body_ArrivalDetails),
                    textColor = PrimaryNavyBlue,
                )
            }
            item { VerticalSpacer(SpacingXXXXXLarge) }
            item {
                Column {
                    SixflagsButton.Primary(
                        text = stringResource(id = R.string.GamingConfirmation_CTA_ViewTicket),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = navigateToPasses,
                    )
                    VerticalSpacer(SpacingNormal)
                    SixflagsButton.Secondary(
                        text = stringResource(id = R.string.GamingConfirmation_CTA_BookMore),
                        modifier = Modifier.fillMaxWidth(),
                        onClick = navigateToSignup,
                    )
                    VerticalSpacer(SpacingNormal)
                }
            }
        }
    }
}

@Suppress("LongMethod")
@Composable
private fun ConfirmedBannerWidget(
    modifier: Modifier = Modifier,
) {
    Box(modifier = modifier.padding(top = SpacingXXXXXLarge)) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(RadiusLarge))
                    .background(PastelGreen)
                    .padding(
                        vertical = SpacingXXLarge,
                    ),
            ) {
                Column {
                    SixflagsText.BodySemiBold(
                        text = stringResource(id = R.string.GamingConfirmation_Header_Caption),
                        textColor = PrimaryNavyBlue,
                        textAlign = Center,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = SpacingMedium),
                    )
                    VerticalSpacer(SpacingXXXXXSmall)
                    SixflagsText.H5(
                        text = stringResource(id = R.string.GamingConfirmation_Header_Title),
                        textColor = PrimaryNavyBlue,
                        textSize = TextSizeXLarge,
                        textAlign = Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            VerticalSpacer(SpacingXXXSmall)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(PERCENT_HALF))
                    .background(PastelGreen)
                    .padding(horizontal = SpacingLarge, vertical = SpacingXXXSmall),
                verticalAlignment = CenterVertically,
            ) {
                Icon(
                    painter = painterResource(id = R.drawable.ic_info_transparent),
                    contentDescription = null,
                )
                HorizontalSpacer(SpacingXXXXXSmall)
                SixflagsText.BodySemiBold(
                    text = stringResource(id = R.string.GamingConfirmation_Header_Info),
                    textColor = PrimaryNavyBlue,
                    textSize = TextSizeDefault,
                )
            }
        }
        Image(
            painter = painterResource(id = R.drawable.ic_confirmed),
            contentDescription = null,
            modifier = Modifier
                .align(TopCenter)
                .graphicsLayer {
                    // translate the Y axis to negative half the components size, so that the center
                    // of the component is anchored to the top of its parent.
                    translationY = (size.height / 2) * -1
                },
        )
    }
}

@Composable
private fun BookingDetailsColumn(
    modifier: Modifier = Modifier,
    state: GamingConfirmationState,
) {
    Column(
        modifier = modifier,
    ) {
        state.reservationInfo.forEachIndexed { index, uiModel ->
            BookingDetailRow(
                modifier = Modifier.fillMaxWidth(),
                titleDetail = uiModel.label,
                descriptionDetail = uiModel.value,
            )
            if (index != state.reservationInfo.lastIndex) {
                Divider()
            }
        }
    }
}

@Composable
private fun BookingDetailRow(
    titleDetail: String,
    descriptionDetail: String,
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .padding(
                top = SpacingNormal,
                bottom = SpacingXXLarge,
            ),
        horizontalArrangement = SpaceBetween,
    ) {
        SixflagsText.BodySemiBold(
            text = titleDetail,
            textColor = PrimaryNavyBlue,
        )
        HorizontalSpacer(size = SpacingNormal)
        SixflagsText.BodySemiBold(
            text = descriptionDetail,
            textColor = PrimaryNavyBlue,
            textAlign = TextAlign.End,
        )
    }
}

@Preview
@Composable
private fun ConfirmationScreenContent_Preview() {
    GamingConfirmationScreenContent(
        state = GamingConfirmationState.initState(),
        navigateToPasses = {},
        navigateToSignup = {},
    )
}
