package com.sixflags.android.core.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.BiasAlignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SwitchButtonSize
import com.sixflags.android.core.ui.theme.Dimens.SwitchHeight
import com.sixflags.android.core.ui.theme.Dimens.SwitchWidth
import com.sixflags.android.core.ui.theme.SecondaryDarkBlue
import com.sixflags.android.core.ui.theme.Tertiary

@Composable
fun SwitchWidget(
    modifier: Modifier = Modifier,
    checked: Boolean,
    onCheckChange: () -> Unit,
) {
    val backgroundColor by animateColorAsState(
        targetValue = if (checked) SecondaryDarkBlue else Tertiary,
    )
    val buttonAlignment by animateFloatAsState(
        targetValue = if (checked) END_ALIGNMENT else START_ALIGNMENT,
    )
    Box(
        modifier = modifier
            .size(SwitchWidth, SwitchHeight)
            .clip(RoundedCornerShape(PERCENT_HALF))
            .background(backgroundColor)
            .clickable(onClick = onCheckChange)
            .padding(horizontal = SpacingXXXXXXSmall),
    ) {
        CircularBox(
            modifier = Modifier
                .size(SwitchButtonSize)
                .align(BiasAlignment(buttonAlignment, CENTER_ALIGNMENT)),
            backgroundColor = White,
            content = {},
        )
    }
}

@Preview
@Composable
private fun Switch_Preview() {
    Column {
        SwitchWidget(checked = true, onCheckChange = {})
        Box(modifier = Modifier.height(SpacingXXXSmall))
        SwitchWidget(checked = false, onCheckChange = {})
    }
}

private const val START_ALIGNMENT = -1F
private const val CENTER_ALIGNMENT = 0F
private const val END_ALIGNMENT = 1F
