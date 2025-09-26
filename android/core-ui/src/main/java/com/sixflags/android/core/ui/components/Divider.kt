package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material.Divider
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import com.sixflags.android.core.ui.theme.ColorBorder
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.Dimens.Zero

/**
 * Divides a Column with a Horizontal Line
 */
@Composable
fun ColumnDivider(
    color: Color = ColorBorder,
    thickness: Dp = OneDp,
    startIndent: Dp = Zero,
    endIndent: Dp = Zero,
) {
    Divider(
        modifier = Modifier.padding(end = endIndent),
        color = color,
        thickness = thickness,
        startIndent = startIndent,
    )
}

/**
 * Divides a Row with a Vertical line
 */
@Composable
fun RowDivider(
    color: Color = ColorBorder,
    thickness: Dp = OneDp,
    startIndent: Dp = Zero,
    endIndent: Dp = Zero,
) {
    Box(
        modifier = Modifier
            .padding(top = startIndent, end = endIndent)
            .background(color)
            .width(thickness)
            .fillMaxHeight(),
    )
}
