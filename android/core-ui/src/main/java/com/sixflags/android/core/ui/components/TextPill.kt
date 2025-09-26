package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.android.core.ui.theme.TertiaryLight

@Composable
fun TextPill(
    modifier: Modifier = Modifier,
    text: String,
    backgroundColor: Color = TertiaryLight,
    textColor: Color = ColorPrimary,
) {
    SixflagsText.BodySemiBold(
        modifier = modifier
            .background(backgroundColor, RoundedCornerShape(PERCENT_HALF))
            .padding(horizontal = SpacingNormal, vertical = SpacingXXXXSmall),
        text = text,
        textSize = TextSizeSmall,
        textColor = textColor,
    )
}
