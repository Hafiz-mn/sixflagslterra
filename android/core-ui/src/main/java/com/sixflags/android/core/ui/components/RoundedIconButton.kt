package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens

@Composable
fun RoundedIconButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ColorPrimary,
    @DrawableRes iconRes: Int,
    iconTint: Color = Color.White,
    onClick: () -> Unit,
) {
    Box(
        modifier = modifier
            .size(Dimens.IconLarge)
            .clip(RoundedCornerShape(PERCENT_HALF))
            .clickable(onClick = onClick)
            .background(backgroundColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(id = iconRes),
            contentDescription = null,
            tint = iconTint,
        )
    }
}

@Preview
@Composable
private fun RoundedIconButton_Preview() {
    RoundedIconButton(
        iconRes = R.drawable.ic_ticket,
        onClick = {},
    )
}
