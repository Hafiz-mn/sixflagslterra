package com.sixflags.android.show.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.IconText
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.components.ShowScheduleList
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.ContentCardDefaultImageHeight
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.kmp.show.presentation.model.ShowUiModel
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_CARD
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_LOCATION
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_TITLE
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_VIEW_DETAIL

@Composable
@Suppress("LongMethod")
internal fun ShowCard(
    modifier: Modifier = Modifier,
    show: ShowUiModel,
    onShowClick: () -> Unit,
) {
    Card(
        elevation = ElevationDefault,
        modifier = modifier
            .fillMaxWidth()
            .tag(SHOW_CARD),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            show.sponsor?.let {
                SponsorCard(modifier = Modifier.padding(SpacingLarge), sponsor = it, shouldShowDivider = false)
            }
            RemoteImage(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(ContentCardDefaultImageHeight),
                imageUrl = show.thumbnailUrl,
            )

            VerticalSpacer(SpacingNormal)

            SixflagsText.H5(
                modifier = Modifier
                    .padding(horizontal = SpacingLarge)
                    .tag(SHOW_TITLE),
                text = show.name,
                maxLines = UiConstants.SHOW_TITLE_MAX_LINE,
            )

            show.locationInPark?.let {
                VerticalSpacer(SpacingXXXSmall)
                IconText(
                    modifier = Modifier
                        .padding(horizontal = SpacingLarge)
                        .tag(SHOW_LOCATION),
                    iconRes = R.drawable.ic_location,
                    text = it,
                )
            }

            VerticalSpacer(SpacingNormal)

            SixflagsText.BodySemiBold(
                modifier = Modifier.padding(horizontal = SpacingLarge),
                text = if (show.startTimes.isNotEmpty()) {
                    stringResource(R.string.Shows_ShowSchedule_Label)
                } else {
                    stringResource(R.string.Shows_ShowSchedule_NoSchedule)
                },
                textColor = Tertiary,
            )

            VerticalSpacer(SpacingXXXSmall)

            ShowScheduleList(
                times = show.startTimes.toImmutableList(),
            )

            VerticalSpacer(SpacingNormal)

            SixflagsButton.Primary(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = SpacingLarge)
                    .tag(SHOW_VIEW_DETAIL),
                text = stringResource(R.string.Shows_ViewDetails),
                onClick = onShowClick,
            )

            VerticalSpacer(SpacingLarge)
        }
    }
}
