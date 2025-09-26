package com.sixflags.android.home.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.contentlist.ContentWidget
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_20
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_35
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.Dimens.ExploreParkServicesBlockSize
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeLarge
import com.sixflags.android.core.ui.theme.PrimaryBrown
import com.sixflags.android.core.ui.theme.SecondaryGreen
import com.sixflags.android.core.ui.theme.SecondaryNavyBlue
import com.sixflags.android.core.ui.theme.SecondaryPurple
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.android.home.R

@Suppress("LongMethod")
@Composable
fun ExploreParkWidget(
    isStartBlock: Boolean,
    isEndBlock: Boolean,
    titleText: String,
    subtitleText: String,
    openThrillRides: () -> Unit,
    openFamilyRides: () -> Unit,
    openEvents: () -> Unit,
    openDining: () -> Unit,
    openShows: () -> Unit,
) {
    ContentWidget(
        roundedTopCorners = isStartBlock,
        roundedBottomCorners = isEndBlock,
        titleText = titleText,
        captionText = subtitleText,
    ) {
        Column(
            modifier =
            Modifier
                .fillMaxWidth()
                .padding(SpacingLarge),
        ) {
            RideCategoryWidget(
                title = stringResource(id = R.string.Home_ExploreParkThrillRides_Title),
                caption = stringResource(id = R.string.Home_ExploreParkThrillRides_Caption),
                titleColor = SecondaryNavyBlue,
                captionColor = SecondaryNavyBlue,
                backgroundRes = R.drawable.bg_thrill_rides,
                onCategoryClick = openThrillRides,
            )

            VerticalSpacer(SpacingXXLarge)

            RideCategoryWidget(
                title = stringResource(id = R.string.Home_ExploreParkFamilyRides_Title),
                caption = stringResource(id = R.string.Home_ExploreParkFamilyRides_Caption),
                backgroundRes = R.drawable.bg_family_rides,
                titleColor = PrimaryBrown,
                captionColor = PrimaryBrown,
                onCategoryClick = openFamilyRides,
            )

            VerticalSpacer(SpacingXXLarge)

            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth(),
            ) {
                ParkServiceWidget(
                    backgroundColor = TertiaryLight,
                    tileText = stringResource(id = R.string.Home_ExploreParkEvents_Title),
                    illustrationRes = R.drawable.illu_events,
                    onServiceClick = openEvents,
                )

                ParkServiceWidget(
                    backgroundColor = SecondaryGreen.copy(alpha = ALPHA_20),
                    tileText = stringResource(id = R.string.Home_ExploreParkDining_Title),
                    illustrationRes = R.drawable.illu_dining,
                    onServiceClick = openDining,
                )

                ParkServiceWidget(
                    backgroundColor = SecondaryPurple.copy(alpha = ALPHA_35),
                    tileText = stringResource(id = R.string.Home_ShowsContent_Title),
                    illustrationRes = R.drawable.illu_shows,
                    onServiceClick = openShows,
                )
            }
        }
    }
}

@Composable
private fun RideCategoryWidget(
    modifier: Modifier = Modifier,
    title: String,
    caption: String,
    titleColor: Color,
    captionColor: Color,
    @DrawableRes backgroundRes: Int,
    onCategoryClick: () -> Unit,
) {
    Box(
        modifier =
        modifier
            .fillMaxWidth()
            .aspectRatio(UiConstants.RIDE_CATEGORY_RADIO)
            .clip(RoundedCornerShape(RadiusLarge))
            .clickable(onCategoryClick),
    ) {
        Column(
            modifier =
            Modifier
                .align(Alignment.TopStart)
                .padding(start = SpacingNormal, top = SpacingNormal),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                SixflagsText.H5(
                    text = title,
                    textColor = titleColor,
                )
                VerticalSpacer(SpacingXXXXSmall)
                Icon(
                    painter = painterResource(id = R.drawable.ic_carret_right),
                    contentDescription = null,
                    tint = titleColor,
                )
            }
            SixflagsText.Body(
                text = caption,
                textColor = captionColor,
            )
        }
        Image(
            painter = painterResource(id = backgroundRes),
            contentDescription = null,
            modifier = Modifier.fillMaxSize(),
            contentScale = ContentScale.Fit,
        )
    }
}

@Suppress("detekt:UnusedParameter")
@Composable
private fun ParkServiceWidget(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    tileText: String,
    illustrationRes: Int,
    onServiceClick: () -> Unit,
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            contentAlignment = Alignment.Center,
            modifier =
            Modifier
                .size(ExploreParkServicesBlockSize)
                .clip(RoundedCornerShape(RadiusLarge))
                .background(backgroundColor)
                .clickable(onServiceClick),
        ) {
            Image(
                painter = painterResource(id = illustrationRes),
                contentDescription = tileText,
            )
        }
        VerticalSpacer(SpacingNormal)

        SixflagsText.H6(
            text = tileText,
            textAlign = TextAlign.Center,
            textSize = TextSizeLarge,
        )
    }
}

@Preview
@Composable
private fun ExploreParkWidget_Preview() {
    ExploreParkWidget(
        isStartBlock = true,
        isEndBlock = true,
        titleText = "Explore the Park",
        subtitleText = "Pick a category",
        openThrillRides = {},
        openFamilyRides = {},
        openDining = {},
        openEvents = {},
        openShows = {},
    )
}
