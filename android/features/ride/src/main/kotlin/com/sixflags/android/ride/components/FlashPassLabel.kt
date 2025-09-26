package com.sixflags.android.ride.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.core.ui.theme.TertiaryRed

@Composable
internal fun FlashPassLabel(
    modifier: Modifier = Modifier,
    flashText: String = stringResource(id = R.string.Home_RidesFlashPass_Label),
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(PERCENT_HALF))
            .background(TertiaryRed)
            .padding(horizontal = SpacingXXSmall, vertical = SpacingXXXXXSmall),
    ) {
        Image(
            painter = painterResource(id = R.drawable.ic_flash_pass),
            contentDescription = null,
        )
        HorizontalSpacer(SpacingXXXXSmall)
        SixflagsText.BodySemiBold(
            text = flashText,
            textSize = TextSizeSmall,
            textColor = PrimaryRed,
        )
    }
}
