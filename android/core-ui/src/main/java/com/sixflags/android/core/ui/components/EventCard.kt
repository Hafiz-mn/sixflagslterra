package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Card
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.EVENT_LIST_CARD_HEIGHT_RATIO
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ContentScrimGradientColors
import com.sixflags.android.core.ui.theme.Dimens.ElevationDefault
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.kmp.core.ui.model.event.EventUiModel
import com.sixflags.kmp.utils.UiTags.EventList.EVENT_CARD
import com.sixflags.kmp.utils.UiTags.EventList.EVENT_DATE
import com.sixflags.kmp.utils.UiTags.EventList.EVENT_TITLE

@Composable
@Suppress("LongMethod")
fun EventCard(
    modifier: Modifier = Modifier,
    event: EventUiModel,
    isAwayFromPark: Boolean = false,
    onEventClick: () -> Unit,
) {
    Card(
        elevation = ElevationDefault,
        modifier = modifier
            .fillMaxWidth()
            .aspectRatio(EVENT_LIST_CARD_HEIGHT_RATIO)
            .tag(EVENT_CARD),
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize(),
        ) {
            RemoteImage(
                modifier = Modifier
                    .fillMaxSize(),
                imageUrl = event.thumbnailUrl,
            )
            if (event.sponsor != null) {
                SponsorCard(
                    modifier = Modifier.background(White).padding(SpacingNormal),
                    sponsor = event.sponsor!!,
                )
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .fillMaxHeight(PERCENT_50)
                    .background(Brush.verticalGradient(ContentScrimGradientColors))
                    .padding(SpacingLarge)
                    .align(Alignment.BottomCenter),
                verticalArrangement = Arrangement.Bottom,
            ) {
                if (!isAwayFromPark) {
                    SixflagsText.BodySemiBold(
                        modifier = Modifier.tag(EVENT_DATE),
                        text = event.date,
                        textColor = White,
                        textSize = TextSizeSmall,
                    )
                }

                VerticalSpacer(SpacingXXXSmall)

                SixflagsText.H4(
                    modifier = Modifier.tag(EVENT_TITLE),
                    text = event.name,
                    textColor = White,
                )

                val isEventAndHasUrl = !event.isGamingHouse && event.url != null
                val isGamingEventAndAtPark = event.isGamingHouse && !isAwayFromPark

                if (isEventAndHasUrl || isGamingEventAndAtPark) {
                    VerticalSpacer(SpacingXXXSmall)
                    SixflagsButton.Outlined(
                        modifier = Modifier.fillMaxWidth(),
                        text = stringResource(
                            if (event.isGamingHouse) {
                                R.string.Events_BookASlot
                            } else {
                                R.string.Events_ViewEvent
                            },
                        ),
                        onClick = onEventClick,
                    )
                }
            }
        }
    }
}
