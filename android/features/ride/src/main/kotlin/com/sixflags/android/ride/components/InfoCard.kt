package com.sixflags.android.ride.components

import androidx.annotation.DrawableRes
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
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Card
import androidx.compose.material.Icon
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HeroBanner
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.SponsorCard
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.WayFindingButton
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconLarge
import com.sixflags.android.core.ui.theme.Dimens.IconXSmall
import com.sixflags.android.core.ui.theme.Dimens.RideDetailContentYOffset
import com.sixflags.android.core.ui.theme.Dimens.RideDetailHeroHeight
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PastelOrange
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryDarkest
import com.sixflags.kmp.ride.presentation.ridedetail.model.RideDetailContent
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.COMING_SOON
import com.sixflags.kmp.ride.presentation.ridelist.model.RideStatusUiModel.OPEN
import com.sixflags.kmp.utils.UiTags.Common.CARD_THUMBNAIL_IMAGE
import com.sixflags.kmp.utils.UiTags.Common.GET_DIRECTIONS_CTA
import com.sixflags.kmp.utils.UiTags.Common.HEADER_SUBTITLE
import com.sixflags.kmp.utils.UiTags.Common.HEADER_TITLE
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_GET_FLASH_PASS
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_LOCATION
import com.sixflags.kmp.utils.UiTags.RideDetail.RIDE_SKIP_LINES
import com.sixflags.kmp.utils.UiTags.RideList.RIDE_FLASH_PASS
import com.sixflags.kmp.utils.UiTags.RideList.RIDE_WAIT_TIME

@Composable
@Suppress("LongMethod")
internal fun InfoCard(
    modifier: Modifier = Modifier,
    info: RideDetailContent.InfoComponent,
    showDirectionsCta: Boolean,
    initiateWayFinding: () -> Unit,
    openWebPage: (String) -> Unit,
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(RideDetailContentYOffset),
    ) {
        Box(
            modifier = Modifier
                .tag(CARD_THUMBNAIL_IMAGE)
                .height(RideDetailHeroHeight),
        ) {
            HeroBanner(
                isLoading = false,
                bannerImageUrl = info.coverImageUrl,
            )
            if (info.rideStatus != OPEN && info.rideStatus != COMING_SOON) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Black.copy(alpha = PERCENT_50)),
                )
            }
        }

        Card {
            Column(
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (info.sponsor != null) {
                    SponsorCard(
                        modifier = Modifier.padding(SpacingNormal),
                        sponsor = info.sponsor!!,
                    )
                }
                Column(modifier = Modifier.padding(SpacingLarge)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        SixflagsText.BodySemiBold(
                            modifier = modifier
                                .weight(ONE)
                                .tag(HEADER_SUBTITLE),
                            text = info.rideType,
                            textColor = Tertiary,
                        )

                        if (info.isFlashPassEligible && info.rideStatus == OPEN) {
                            FlashPassLabel(
                                modifier = Modifier.tag(RIDE_FLASH_PASS),
                                flashText = stringResource(id = R.string.RideDetails_TheFlashPass_Trademark_Label),
                            )
                        }
                    }

                    VerticalSpacer(SpacingXXSmall)

                    SixflagsText.H4(
                        modifier = Modifier.tag(HEADER_TITLE),
                        text = info.name,
                        textColor = ColorPrimary,
                    )

                    VerticalSpacer(SpacingXXXSmall)
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(SpacingXXXXXSmall),
                    ) {
                        info.waitTime?.let {
                            IconText(
                                modifier = Modifier.wrapContentWidth().tag(RIDE_WAIT_TIME),
                                iconRes = R.drawable.ic_waittime,
                                rideStatus = info.rideStatus,
                                text = it,
                            )

                            if (info.isLive) {
                                SixflagsText.Caption(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(PERCENT_HALF))
                                        .background(PrimaryRed)
                                        .padding(horizontal = SpacingXXXXSmall, vertical = SpacingXXXXXSmall),
                                    text = stringResource(id = R.string.Ride_Live_Label),
                                    textColor = MaterialTheme.colors.onPrimary,
                                    textSize = Dimens.TextSizeXXXSmall,
                                )
                            }
                        }
                    }

                    info.parkSection?.let {
                        VerticalSpacer(SpacingXXXSmall)
                        IconText(
                            modifier = Modifier.wrapContentWidth().tag(RIDE_LOCATION),
                            iconRes = R.drawable.ic_location,
                            rideStatus = info.rideStatus,
                            text = it,
                        )
                    }

                    if (showDirectionsCta) {
                        VerticalSpacer(SpacingXXLarge)

                        WayFindingButton(
                            modifier = Modifier.tag(GET_DIRECTIONS_CTA),
                            isEnabled = info.rideStatus == OPEN,
                            onClick = initiateWayFinding,
                        )
                    }

                    if (info.isFlashPassEligible && info.rideStatus == OPEN) {
                        VerticalSpacer(SpacingXXXSmall)

                        FlashPassCard(
                            modifier = Modifier.tag(RIDE_FLASH_PASS),
                            oneShotFlashPassUrl = info.oneShotFlashPassUrl,
                            dailyFlashPassUrl = info.dailyFlashPassUrl,
                            openWebPage = openWebPage,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun IconText(
    modifier: Modifier = Modifier,
    rideStatus: RideStatusUiModel,
    @DrawableRes iconRes: Int,
    text: String,
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingXXXXXSmall),
    ) {
        Icon(
            modifier = modifier.size(IconXSmall),
            painter = painterResource(iconRes),
            tint = if (rideStatus == OPEN || rideStatus == COMING_SOON) ColorPrimary else Tertiary,
            contentDescription = null,
        )
        SixflagsText.BodySemiBold(
            text = text,
            textColor = Tertiary,
            textSize = TextSizeSmall,
        )
    }
}

@Composable
private fun FlashPassCard(
    modifier: Modifier = Modifier,
    oneShotFlashPassUrl: String?,
    dailyFlashPassUrl: String?,
    openWebPage: (String) -> Unit,
) {
    Column(
        modifier = modifier
            .background(
                color = PastelOrange,
                shape = MaterialTheme.shapes.medium,
            )
            .padding(SpacingLarge),
    ) {
        FlashPassCardTitle()

        if (oneShotFlashPassUrl != null) {
            VerticalSpacer(SpacingNormal)
            SixflagsButton.Tertiary(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(R.string.RideDetails_FlashPassCard_OneShot_CTA),
                onClick = { openWebPage(oneShotFlashPassUrl) },
            )
        }

        if (dailyFlashPassUrl != null) {
            VerticalSpacer(SpacingNormal)

            SixflagsText.BodySemiBold(
                modifier = Modifier
                    .fillMaxWidth()
                    .tag(RIDE_SKIP_LINES),
                text = stringResource(R.string.RideDetails_FlashPassCard_Title),
                textSize = TextSizeSmall,
                textColor = ColorPrimary,
                textAlign = TextAlign.Center,
            )

            SixflagsText.BodySemiBold(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(SpacingXXXSmall)
                    .clickable { openWebPage(dailyFlashPassUrl) }
                    .tag(RIDE_GET_FLASH_PASS),
                text = stringResource(R.string.RideDetails_FlashPassCard_BuyLabel),
                textSize = TextSizeSmall,
                textColor = TertiaryDarkest,
                textAlign = TextAlign.Center,
                textDecoration = TextDecoration.Underline,
            )
        }
    }
}

@Composable
fun FlashPassCardTitle(
    modifier: Modifier = Modifier,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingXXXSmall),
    ) {
        Image(
            modifier = Modifier.size(IconLarge),
            painter = painterResource(id = R.drawable.ic_flash_pass),
            contentDescription = null,
        )

        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(SpacingXXXXXXSmall),
        ) {
            SixflagsText.BodySemiBold(
                text = stringResource(R.string.RideDetails_FlashPassCard_TheFlashPass),
                textColor = PrimaryRed,
            )
            SixflagsText.Body(
                text = stringResource(R.string.RideDetails_FlashPassCard_Caption),
            )
        }
    }
}
