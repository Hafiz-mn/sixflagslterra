package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.IconXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.Tertiary

@Composable
fun IconText(
    modifier: Modifier = Modifier,
    @DrawableRes iconRes: Int,
    text: String,
    textSize: TextUnit = TextSizeSmall,
    iconTint: Color = ColorPrimary,
    textColor: Color = Tertiary,
    maxLines: Int = Int.MAX_VALUE,
    iconSize: Dp = IconXSmall,
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(SpacingXXXSmall),
    ) {
        Icon(
            modifier = Modifier.size(iconSize),
            painter = painterResource(iconRes),
            tint = iconTint,
            contentDescription = null,
        )
        SixflagsText.BodySemiBold(
            text = text,
            textColor = textColor,
            textSize = textSize,
            maxLines = maxLines,
        )
    }
}
