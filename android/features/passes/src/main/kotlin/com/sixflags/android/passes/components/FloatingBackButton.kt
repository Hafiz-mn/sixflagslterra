package com.sixflags.android.passes.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.theme.ColorBackground
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.passes.R

@Composable
fun FloatingBackButton(
    modifier: Modifier = Modifier,
    backgroundColor: Color = ColorBackground,
    foregroundColor: Color = ColorPrimary,
    onClick: () -> Unit,
) {
    RoundedIconButton(
        modifier = modifier,
        iconRes = R.drawable.ic_back,
        backgroundColor = backgroundColor,
        iconTint = foregroundColor,
        onClick = onClick,
    )
}
