package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.SHOW_LIST_CARD_HEIGHT_RATIO
import com.sixflags.android.core.ui.core.UiConstants.SHOW_TITLE_MAX_LINE
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.Zero
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.core.ui.model.SponsorUiModel
import com.sixflags.kmp.home.presentation.parkhome.model.ShowUiModel
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_CARD
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_LOCATION
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_TITLE
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_VIEW_DETAIL

@Suppress("LongMethod")
@Composable
fun ShowCard(
    show: ShowUiModel,
    onViewShow: (showId: Int) -> Unit,
) {
    ContentCard(
        modifier = Modifier
            .tag(SHOW_CARD)
            .aspectRatio(SHOW_LIST_CARD_HEIGHT_RATIO),
        imageUrl = show.thumbnailUrl,
        imageBottomCaption = {
            if (show.sponsor != null) {
                SponsorCard(
                    modifier = Modifier
                        .padding(SpacingNormal)
                        .background(Color.White),
                    sponsor = show.sponsor!!,
                    shouldShowDivider = true,
                )
            }
        },
        contentBody = {
            Column(
                modifier = Modifier.padding(SpacingLarge),
            ) {
                SixflagsText.H5(
                    modifier = Modifier.tag(SHOW_TITLE),
                    text = show.name,
                    maxLines = SHOW_TITLE_MAX_LINE,
                )
                show.locationInPark?.let {
                    VerticalSpacer(SpacingXXXSmall)
                    IconText(
                        modifier = Modifier.tag(SHOW_LOCATION),
                        iconRes = R.drawable.ic_location,
                        text = it,
                    )
                }
                VerticalSpacer(SpacingNormal)
                SixflagsText.BodySemiBold(
                    text = if (show.startTimes.isNotEmpty()) {
                        stringResource(R.string.Shows_ShowSchedule_Label)
                    } else {
                        stringResource(R.string.Shows_ShowSchedule_NoSchedule)
                    },
                    textColor = Tertiary,
                )
                VerticalSpacer(SpacingXXXSmall)
                ShowScheduleList(
                    contentPadding = PaddingValues(start = Zero, end = SpacingLarge),
                    times = show.startTimes.toImmutableList(),
                )
                VerticalSpacer(SpacingMedium)
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.BottomCenter,
                ) {
                    Column {
                        SixflagsButton.Primary(
                            modifier = Modifier
                                .fillMaxWidth()
                                .tag(SHOW_VIEW_DETAIL),
                            text = stringResource(R.string.Shows_ViewDetails),
                            onClick = { onViewShow(show.id) },
                        )
                    }
                }
                VerticalSpacer(SpacingLarge)
            }
        },
    )
}

@Preview
@Composable
private fun ShowCard_Preview() {
    val show = ShowUiModel(
        id = 1,
        name = "Buffalo Trading Post",
        locationInPark = "Rockville to Crackaxle Canyon Screamp ...",
        thumbnailUrl = "",
        startTimes = listOf("5:00 PM", "7:00 PM", "10:00 P.M"),
        sponsor = SponsorUiModel("Twix", "https://staging-static.6flags.com/wp-content/uploads/Twix-Logo.png"),
    )
    ShowCard(show = show, onViewShow = {})
}
