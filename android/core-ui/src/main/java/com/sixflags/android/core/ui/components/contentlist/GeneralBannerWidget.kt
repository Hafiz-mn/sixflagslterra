package com.sixflags.android.core.ui.components.contentlist

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale.Companion.FillBounds
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal

@Composable
fun GeneralBannerWidget(
    titleText: String?,
    captionText: String?,
    headerText: String,
    descriptionText: String,
    secondDescriptionText: String?,
    buttonText: String,
    onClick: () -> Unit,
    @DrawableRes background: Int,
) {
    ContentWidget(
        titleText = titleText,
        captionText = captionText,
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = SpacingNormal, start = SpacingNormal, end = SpacingNormal)
                .aspectRatio(UiConstants.GAMING_HERO_ASPECT_RATIO)
                .clip(RoundedCornerShape(Dimens.RadiusLarge)),
        ) {
            Image(
                painter = painterResource(id = background),
                modifier = Modifier.fillMaxSize(),
                contentDescription = null,
                contentScale = FillBounds,
            )
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(SpacingNormal),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                Column {
                    SixflagsText.H4(
                        modifier = Modifier,
                        text = headerText,
                        textColor = Color.White,
                    )
                }
                Column {
                    SixflagsText.BodySemiBold(
                        modifier = Modifier,
                        text = descriptionText,
                        textColor = Color.White,
                    )
                    secondDescriptionText?.let {
                        SixflagsText.Body(
                            modifier = Modifier,
                            text = secondDescriptionText,
                            textColor = Color.White,
                        )
                    }
                    VerticalSpacer(size = SpacingNormal)

                    Row {
                        SixflagsButton.Primary(
                            modifier = Modifier,
                            text = buttonText,
                            onClick = onClick,
                            followingIcon = R.drawable.ic_carret_right,
                        )
                    }
                }
            }
        }
    }
}

@Preview
@Composable
private fun GeneralBannerWidget_Preview() {
    GeneralBannerWidget(
        titleText = "",
        captionText = "",
        headerText = "Black Friday",
        descriptionText = "55% Off Add-Ons",
        secondDescriptionText = "Up To $20 Off Season Passes",
        background = R.drawable.bg_black_friday,
        buttonText = "Buy Now",
        onClick = {},
    )
}
