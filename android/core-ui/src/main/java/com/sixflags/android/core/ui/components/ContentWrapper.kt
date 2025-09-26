package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.Zero

@Composable
fun ContentWrapper(
    modifier: Modifier = Modifier,
    roundedTopCorners: Boolean = false,
    roundedBottomCorners: Boolean = false,
) {
    val topRadius = if (roundedTopCorners) RadiusLarge else Zero
    val bottomRadius = if (roundedBottomCorners) RadiusLarge else Zero
    val clipShape = RoundedCornerShape(
        topStart = topRadius,
        topEnd = topRadius,
        bottomEnd = bottomRadius,
        bottomStart = bottomRadius,
    )
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(Dimens.SpacingLarge)
            .clip(clipShape)
            .background(Color.White),
    )
}
