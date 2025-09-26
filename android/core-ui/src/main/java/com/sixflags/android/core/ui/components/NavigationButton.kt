package com.sixflags.android.core.ui.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.kmp.utils.UiTags.Common.BACK_BUTTON

@Composable
fun NavigationButton(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
    invertBackButton: Boolean,
) {
    RoundedIconButton(
        modifier = modifier.tag(BACK_BUTTON),
        backgroundColor = if (invertBackButton) ColorPrimary else Color.White,
        iconRes = R.drawable.ic_back,
        iconTint = if (invertBackButton) Color.White else ColorPrimary,
        onClick = navigateBack,
    )
}
