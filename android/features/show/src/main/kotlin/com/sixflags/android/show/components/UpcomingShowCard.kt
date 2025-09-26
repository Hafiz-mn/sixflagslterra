package com.sixflags.android.show.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.IconText
import com.sixflags.android.core.ui.components.RemoteImage
import com.sixflags.android.core.ui.components.ShowScheduleList
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.core.UiConstants.SHOW_LIST_CARD_HEIGHT_RATIO
import com.sixflags.android.core.ui.core.toImmutableList
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ContentScrimGradientColors
import com.sixflags.android.core.ui.theme.Dimens.IconXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.kmp.show.presentation.model.ShowUiModel
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_CARD
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_FEATURED
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_LOCATION
import com.sixflags.kmp.utils.UiTags.ShowList.SHOW_TITLE

@Composable
internal fun UpcomingShowCard(
    modifier: Modifier = Modifier,
    show: ShowUiModel,
    onShowClick: () -> Unit,
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(SHOW_LIST_CARD_HEIGHT_RATIO)
            .tag(SHOW_CARD),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(onShowClick),
        ) {
            RemoteImage(
                modifier = Modifier
                    .fillMaxHeight(),
                imageUrl = show.thumbnailUrl,
            )
            show.sponsor?.let {
                SponsorCard(
                    modifier = Modifier.padding(SpacingNormal),
                    sponsor = it,
                    shouldShowDivider = false,
                )
            }
            UpcomingShowLabel(
                modifier = Modifier
                    .padding(
                        horizontal = SpacingNormal,
                        vertical = SpacingLarge,
                    )
                    .tag(SHOW_FEATURED),
            )

            ShowContent(
                modifier = Modifier.align(Alignment.BottomCenter),
                show = show,
            )
        }
    }
}

@Composable
private fun ShowContent(
    modifier: Modifier = Modifier,
    show: ShowUiModel,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .fillMaxHeight(PERCENT_50)
            .background(Brush.verticalGradient(ContentScrimGradientColors))
            .padding(vertical = SpacingLarge),
        verticalArrangement = Arrangement.Bottom,
    ) {
        SixflagsText.H5(
            modifier = Modifier
                .padding(horizontal = SpacingLarge)
                .tag(SHOW_TITLE),
            text = show.name,
            textColor = White,
        )

        show.locationInPark?.let {
            VerticalSpacer(SpacingXXXSmall)
            IconText(
                modifier = Modifier
                    .padding(horizontal = SpacingLarge)
                    .tag(SHOW_LOCATION),
                iconRes = R.drawable.ic_location,
                iconTint = White,
                text = it,
                textColor = White,
            )
        }

        VerticalSpacer(SpacingNormal)

        SixflagsText.BodySemiBold(
            modifier = Modifier
                .padding(horizontal = SpacingLarge),
            text = if (show.startTimes.isNotEmpty()) {
                stringResource(R.string.Shows_ShowSchedule_Label)
            } else {
                stringResource(R.string.Shows_ShowSchedule_NoSchedule)
            },
            textColor = White,
        )

        if (show.startTimes.isNotEmpty()) {
            VerticalSpacer(SpacingXXXSmall)

            ShowScheduleList(
                times = show.startTimes.toImmutableList(),
            )
        }

        VerticalSpacer(SpacingNormal)
    }
}

@Composable
private fun UpcomingShowLabel(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier
            .background(SecondaryDarkBlue, RoundedCornerShape(PERCENT_HALF))
            .padding(horizontal = SpacingXXSmall, vertical = SpacingXXXXXSmall),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingXXXSmall),
    ) {
        Icon(
            modifier = Modifier.size(IconXXSmall),
            painter = painterResource(R.drawable.ic_featured_star),
            tint = White,
            contentDescription = null,
        )
        SixflagsText.Body(
            text = stringResource(R.string.Shows_UpcomingShow_Label),
            textColor = White,
            textSize = TextSizeSmall,
        )
    }
}
