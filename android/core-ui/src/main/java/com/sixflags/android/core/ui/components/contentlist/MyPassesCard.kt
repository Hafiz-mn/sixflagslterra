package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_60
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.IconDefault
import com.sixflags.android.core.ui.theme.Dimens.IconLarge
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.PaddingHalf
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall

@Composable
fun MyPassesCard(
    modifier: Modifier = Modifier,
    passCount: Int,
    onClick: () -> Unit,
) {
    RoundedBox(
        modifier = modifier,
        backgroundColor = ColorPrimary,
        onClick = onClick,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                modifier = Modifier.size(IconLarge),
                painter = painterResource(id = R.drawable.ic_ticket),
                contentDescription = null,
                tint = Color.White,
            )
            HorizontalSpacer(size = PaddingDefault)
            Column(
                modifier = Modifier.weight(1F),
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    SixflagsText.H5(
                        text = stringResource(id = R.string.AwayFromPark_MyPassesContent_Title),
                        textColor = Color.White,
                    )
                    HorizontalSpacer(size = PaddingHalf)
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(PERCENT_HALF))
                            .size(IconDefault)
                            .background(ColorSecondary),
                        contentAlignment = Alignment.Center,
                    ) {
                        SixflagsText.Button(
                            text = passCount.toString(),
                            textAlign = TextAlign.Center,
                            textColor = Color.White,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(SpacingXXXXXSmall))
                SixflagsText.Body(
                    text = stringResource(id = R.string.AwayFromPark_MyPassesContent_Caption),
                    textColor = Color.White.copy(alpha = ALPHA_60),
                )
            }

            Image(
                modifier = Modifier.padding(end = Dimens.PaddingScreen),
                painter = painterResource(id = R.drawable.ic_carret_right),
                contentDescription = null,
            )
        }
    }
}

@Preview
@Composable
private fun MyPassesWidget_Preview() {
    MyPassesCard(passCount = 6, onClick = {})
}
