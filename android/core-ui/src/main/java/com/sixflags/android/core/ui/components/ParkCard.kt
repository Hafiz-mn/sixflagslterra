package com.sixflags.android.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement.SpaceBetween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.PaddingThreeHalves
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.core.ui.theme.SecondaryGreen
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryDarkGreen
import com.sixflags.kmp.home.presentation.awayfrompark.model.ParkUiModel
import com.sixflags.kmp.home.presentation.model.AccessibilityLinks
import com.sixflags.kmp.utils.UiTags.Home.PARK_CARD_CTA
import com.sixflags.kmp.utils.UiTags.ParkList.PARK_CARD
import com.sixflags.kmp.utils.UiTags.ParkList.PARK_NAME
import com.sixflags.kmp.utils.UiTags.ParkList.PARK_REGION

/**
 * Created by dara on 10/02/2023.
 */
@SuppressWarnings("LongMethod")
@Composable
fun ParkCard(
    park: ParkUiModel,
    onExplorePark: () -> Unit,
) {
    ContentCard(
        modifier = Modifier.tag(PARK_CARD),
        imageUrl = park.parkImageUrl,
        imageCaption = {
            Row(
                horizontalArrangement = SpaceBetween,
                verticalAlignment = CenterVertically,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        vertical = SpacingNormal,
                        horizontal = SpacingLarge,
                    ),
            ) {
                SixflagsText.Body(
                    text = park.state,
                    textSize = TextSizeSmall,
                    textColor = Color.White,
                    modifier = Modifier
                        .background(
                            color = ColorPrimary,
                            shape = RoundedCornerShape(SpacingLarge),
                        )
                        .padding(
                            vertical = SpacingXXXXXSmall,
                            horizontal = SpacingXXSmall,
                        ),
                )
                if (park.isPassAvailable) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_pass_available),
                        contentDescription = null,
                    )
                }
            }
        },
        contentBody = {
            Column(
                modifier = Modifier
                    .padding(PaddingDefault),
            ) {
                SixflagsText.H5(
                    modifier = Modifier.tag(PARK_NAME),
                    text = park.name,
                    maxLines = 1,
                )
                VerticalSpacer(SpacingXXSmall)
                ParkInfoText(
                    text = park.locationText,
                    textColor = Tertiary,
                )
                VerticalSpacer(SpacingXXSmall)
                Row(verticalAlignment = CenterVertically) {
                    ParkIsOpenText(park.isOpen)
                    HorizontalSpacer(SpacingXXSmall)
                    if (park.openTimeText != null) {
                        ParkInfoText(
                            text = park.openTimeText!!,
                            textColor = Tertiary,
                        )
                    }
                }
                VerticalSpacer(PaddingThreeHalves)
                Box(
                    modifier = Modifier
                        .align(CenterHorizontally)
                        .fillMaxSize(),
                ) {
                    SixflagsButton.Primary(
                        text = stringResource(id = R.string.ParkCard_ExplorePark),
                        onClick = onExplorePark,
                        modifier = Modifier
                            .tag(PARK_CARD_CTA)
                            .fillMaxSize()
                            .align(BottomCenter),
                    )
                }
            }
        },
    )
}

@Composable
private fun ParkIsOpenText(isOpen: Boolean) {
    Row(verticalAlignment = CenterVertically) {
        Icon(
            painterResource(id = R.drawable.ic_green_dot),
            contentDescription = null,
            tint = if (isOpen) SecondaryGreen else PrimaryRed,
        )
        HorizontalSpacer(SpacingXXXXXSmall)
        ParkInfoText(
            text = stringResource(
                id = if (isOpen) R.string.ParkCard_ParkOpen else R.string.ParkCard_ParkClosed,
            ),
            textColor = if (isOpen) TertiaryDarkGreen else PrimaryRed,
        )
    }
}

@Composable
private fun ParkInfoText(text: String, textColor: Color) {
    SixflagsText.H6(
        modifier = Modifier.tag(PARK_REGION),
        text = text,
        textColor = textColor,
        textSize = TextSizeSmall,
    )
}

@Preview
@Composable
private fun ParkCard_Preview() {
    val park = ParkUiModel(
        parkId = 90,
        name = "Six Flags Great Adventure With a really long name",
        state = "New Jersey",
        isOpen = true,
        openTimeText = "Park hours 10:00 - 21:00",
        locationText = "90 Miles away  •  Jackson, NJ",
        showMap = false,
        longitude = 78.0,
        latitude = 22.7,
        parkImageUrl = "https://www.sixflags.com/sites/default/files/mobile/SFOT_Blur_1080x530.jpg",
        isPassAvailable = true,
        accessibilityLinks = AccessibilityLinks("", emptyList()),
    )
    ParkCard(park = park, onExplorePark = {})
}
