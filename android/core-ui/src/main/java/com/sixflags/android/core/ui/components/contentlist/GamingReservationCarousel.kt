package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.kmp.home.presentation.parkhome.model.GamingReservationUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ParkHomeContent.GamingReservationComponent

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun GamingReservationCarousel(
    modifier: Modifier = Modifier,
    model: GamingReservationComponent,
    navigateToPasses: (reservationId: Long) -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    topStart = RadiusLarge,
                    topEnd = RadiusLarge,
                ),
            )
            .background(White),
    ) {
        CarouselWidget(
            pagerState = rememberPagerState {
                model.gamingReservationList.count()
            },
            pageCount = model.gamingReservationList.count(),
            contentPadding = PaddingValues(bottom = SpacingLarge),
        ) { index ->
            val reservation = model.gamingReservationList[index]
            BookedTimeSlotBox(
                reservation = reservation,
                onClick = { navigateToPasses(reservation.id) },
            )
        }
    }
}

@Composable
private fun BookedTimeSlotBox(
    reservation: GamingReservationUiModel,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(RadiusLarge))
            .background(PrimaryRed)
            .padding(SpacingXXLarge),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Icon(
                painter = painterResource(id = R.drawable.ic_gaming_house),
                contentDescription = null,
                tint = White,
            )
            HorizontalSpacer(size = SpacingLarge)
            Column(modifier = Modifier.weight(ONE)) {
                SixflagsText.Button(
                    text = stringResource(id = R.string.Gaming_TimeSlot_Booking_Header_Banner),
                    textColor = White,
                )
                SixflagsText.Button(
                    text = reservation.captionText,
                    textColor = White,
                    textSize = TextSizeSmall,
                )
            }
            SixflagsText.H6(
                modifier = Modifier
                    .align(CenterVertically)
                    .clickable(onClick = onClick),
                text = stringResource(R.string.Gaming_TimeSlot_Banner_View_Label).uppercase(),
                textColor = White,
            )
        }
    }
}

@Preview
@Composable
private fun GamingReservationCarousel_Preview() {
    val items = listOf(
        GamingReservationUiModel(
            id = 1,
            captionText = "4 min to go • 11:40 - 12:00",
        ),
        GamingReservationUiModel(
            id = 2,
            captionText = "Please go now • 11:40 - 12:00",
        ),
    )
    val model = GamingReservationComponent(
        inProgress = false,
        errorMessage = null,
        gamingReservationList = items,
    )
    GamingReservationCarousel(model = model, navigateToPasses = {})
}
