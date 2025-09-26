package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign.Companion.Center
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.SecondaryPurple

@Composable
fun UpgradePassCard(
    modifier: Modifier = Modifier,
    upgradePass: () -> Unit,
) {
    RoundedBox(
        modifier = modifier,
        backgroundColor = SecondaryPurple,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Image(
                painter = painterResource(id = R.drawable.ic_pass_types),
                contentDescription = null,
            )
            VerticalSpacer(SpacingNormal)
            SixflagsText.H5(
                text = stringResource(id = R.string.Home_UpgradePass_Title),
                textColor = White,
            )
            VerticalSpacer(SpacingXXXSmall)
            SixflagsText.Caption(
                text = stringResource(id = R.string.Home_UpgradePass_Caption),
                textAlign = Center,
                textColor = White,
            )
            VerticalSpacer(SpacingNormal)
            SixflagsButton.Outlined(
                modifier = Modifier.fillMaxWidth(),
                text = stringResource(id = R.string.Home_UpgradePass_CTA),
                leadingIcon = R.drawable.ic_stars,
                onClick = upgradePass,
            )
        }
    }
}

@Preview
@Composable
private fun UpgradePassCard_Preview() {
    UpgradePassCard {}
}
