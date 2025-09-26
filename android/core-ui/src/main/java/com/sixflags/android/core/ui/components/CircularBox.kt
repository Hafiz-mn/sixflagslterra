package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF

@Composable
fun CircularBox(
    modifier: Modifier = Modifier,
    backgroundColor: Color,
    content: @Composable BoxScope.() -> Unit,
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(PERCENT_HALF))
            .background(backgroundColor),
        content = content,
    )
}

@Preview
@Composable
fun CircularBox_Preview() {
    CircularBox(backgroundColor = Color.Cyan, modifier = Modifier.size(50.dp)) {
    }
}
