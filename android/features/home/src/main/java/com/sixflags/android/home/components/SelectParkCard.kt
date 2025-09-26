package com.sixflags.android.home.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorSecondary
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SelectParkImageSize
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.kmp.utils.UiTags.Home.AFP_SELECT_PARK

@Composable
fun SelectParkCard(
    modifier: Modifier = Modifier,
    onClick: () -> Unit = {},
) {
    RoundedBox(
        modifier = Modifier
            .tag(AFP_SELECT_PARK)
            .then(modifier),
        backgroundColor = ColorSecondary,
        onClick = onClick,
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = CenterVertically,
        ) {
            Image(
                modifier = Modifier
                    .size(SelectParkImageSize)
                    .clip(RoundedCornerShape(RadiusLarge)),
                painter = painterResource(id = R.drawable.img_coaster_action),
                contentScale = ContentScale.Fit,
                contentDescription = null,
            )
            HorizontalSpacer(size = PaddingDefault)
            Column {
                SixflagsText.H5(
                    text = stringResource(id = R.string.AwayFromPark_SelectParkContent_Title),
                    textColor = White,
                )
                Spacer(modifier = Modifier.height(SpacingXXXXXSmall))
                SixflagsText.Body(
                    text = stringResource(id = R.string.AwayFromPark_SelectParkContent_Caption),
                    textColor = White,
                )
            }
            HorizontalSpacer(weight = ONE)
            Icon(
                painter = painterResource(id = R.drawable.ic_carret_right),
                contentDescription = null,
                tint = White,
            )
        }
    }
}

@Preview
@Composable
private fun SelectParkWidget_Preview() {
    SelectParkCard()
}
