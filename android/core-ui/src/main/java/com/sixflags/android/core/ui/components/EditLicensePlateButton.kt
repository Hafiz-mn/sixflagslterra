package com.sixflags.android.core.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.extensions.removeHorizontalPadding
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeMedium
import com.sixflags.android.core.ui.theme.SpeedyPassColor

@Composable
fun EditLicensePlateButton(
    modifier: Modifier = Modifier,
    hasSpeedyLogoAccess: Boolean = false,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(100.dp)
            .clip(RoundedCornerShape(bottomStart = RadiusLarge, bottomEnd = RadiusLarge))
            .clickable(onClick = onClick)
            .background(SpeedyPassColor),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(SpacingNormal),
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Column(
                horizontalAlignment = Alignment.Start,
            ) {
                SixflagsText.BodySemiBold(
                    text = stringResource(id = R.string.AddOn_SpeedyPass_Header),
                    textColor = Color.White,
                    textSize = TextSizeMedium,
                )
                VerticalSpacer(SpacingXXSmall)
                Row {
                    SixflagsText.BodySemiBold(
                        text = stringResource(id = R.string.AddOn_SpeedyPass_Edit_CTA),
                        textColor = Color.White,
                        textSize = TextSizeMedium,
                        textDecoration = TextDecoration.Underline,
                    )
                    VerticalSpacer(SpacingXXXXSmall)
                    Icon(
                        painterResource(id = R.drawable.ic_carret_right),
                        contentDescription = null,
                        tint = Color.White,
                    )
                }
            }
            if (hasSpeedyLogoAccess) {
                HorizontalSpacer(size = SpacingNormal)
                Column(
                    modifier = Modifier.removeHorizontalPadding(SpacingNormal),
                    horizontalAlignment = Alignment.End,
                ) {
                    Image(
                        modifier = Modifier.size(Dimens.ListItemThumbSize),
                        painter = painterResource(id = R.drawable.img_speedy),
                        contentDescription = null,
                        contentScale = ContentScale.FillHeight,
                    )
                }
            }
        }
    }
}

@Composable
@Preview
fun EditLicensePlateButton_Preview() {
    EditLicensePlateButton(hasSpeedyLogoAccess = true) {}
}
