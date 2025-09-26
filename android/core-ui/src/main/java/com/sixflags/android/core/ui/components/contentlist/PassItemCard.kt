package com.sixflags.android.core.ui.components.contentlist

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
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
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.SecondaryYellow

@Composable
fun PassItemCard(
    modifier: Modifier = Modifier,
    @DrawableRes backgroundPass: Int,
    @StringRes titleCard: Int,
    titleColor: Color,
    @StringRes subtitleCard: Int,
    @StringRes buttonText: Int,
    onClick: () -> Unit,
) {
    ContentWidget {
        Box(
            modifier = modifier
                .fillMaxWidth()
                .padding(start = Dimens.SpacingNormal, end = Dimens.SpacingNormal)
                .aspectRatio(UiConstants.MOBILE_FOOD_ORDERING_CARD_RATIO)
                .clip(RoundedCornerShape(Dimens.RadiusLarge)),
        ) {
            Image(
                painter = painterResource(id = backgroundPass),
                modifier = Modifier.fillMaxSize(),
                contentDescription = null,
                contentScale = ContentScale.FillBounds,
            )
            VerticalSpacer(Dimens.SpacingNormal)
            Column(
                modifier = Modifier
                    .fillMaxHeight()
                    .padding(Dimens.SpacingNormal),
                verticalArrangement = Arrangement.SpaceBetween,
            ) {
                SixflagsText.BodySemiBold(
                    modifier = Modifier,
                    text = stringResource(id = titleCard),
                    textColor = titleColor,
                )
                PassButtonContent(subtitleCard, buttonText, onClick)
            }
        }
    }
}

@Composable
private fun PassButtonContent(subtitleCard: Int, buttonText: Int, onClick: () -> Unit) {
    Column {
        SixflagsText.BodySemiBold(
            modifier = Modifier,
            text = stringResource(id = subtitleCard),
            textColor = Color.White,
        )
        Row {
            SixflagsText.H6(
                modifier = Modifier,
                text = stringResource(id = buttonText),
                textColor = Color.White,
            )
            HorizontalSpacer(size = Dimens.PaddingHalf)
            Icon(
                modifier = Modifier.clickable(onClick = onClick),
                painter = painterResource(id = R.drawable.ic_carret_right),
                contentDescription = null,
                tint = Color.White,
            )
        }
    }
}

@Preview
@Composable
private fun PassItemCard_Preview() {
    PassItemCard(
        backgroundPass = R.drawable.bg_flash_pass_f,
        titleCard = R.string.AddOn_FlashPass_Header,
        subtitleCard = R.string.AddOn_FlashPass_Title,
        buttonText = R.string.AddOn_FlashPass_CTA,
        titleColor = SecondaryYellow,
    ) {}
}
