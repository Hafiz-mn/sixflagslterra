package com.sixflags.android.gaming.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.ColaRed
import com.sixflags.android.core.ui.theme.Dimens.CocaColaHeight
import com.sixflags.android.core.ui.theme.Dimens.CocaColaWidth
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SponsorBannerHeight
import com.sixflags.android.features.gaming.R

@Composable
fun SponsorBannerWidget(
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(SponsorBannerHeight)
            .clip(RoundedCornerShape(topStart = RadiusLarge, topEnd = RadiusLarge))
            .background(ColaRed),
        contentAlignment = Center,
    ) {
        Row(verticalAlignment = CenterVertically) {
            SixflagsText.Body(
                text = stringResource(id = R.string.Gaming_Sponsor_Title),
                textColor = White,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            Image(
                modifier = Modifier.size(CocaColaWidth, CocaColaHeight),
                painter = painterResource(id = R.drawable.img_coca_cola),
                contentDescription = null,
            )
        }
    }
}

@Preview
@Composable
private fun SponsorBannerWidget_Preview() {
    SponsorBannerWidget()
}
