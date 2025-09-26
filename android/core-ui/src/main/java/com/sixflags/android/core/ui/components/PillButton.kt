package com.sixflags.android.core.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.extensions.clickable
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.SpacingSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall

@Composable
fun PillButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = White,
    border: BorderStroke = BorderStroke(OneDp, Transparent),
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    Row(
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .clip(RoundedCornerShape(PERCENT_HALF))
            .border(
                border = border,
                shape = RoundedCornerShape(PERCENT_HALF),
            )
            .background(backgroundColor)
            .clickable(onClick = onClick)
            .padding(horizontal = SpacingSmall, vertical = SpacingXXXSmall),
    ) {
        content()
    }
}

@Preview
@Composable
private fun PillButton_Preview() {
    PillButton(
        onClick = {},
        border = BorderStroke(OneDp, Color.Red),
    ) {
        Text(text = "Pill")
    }
}
