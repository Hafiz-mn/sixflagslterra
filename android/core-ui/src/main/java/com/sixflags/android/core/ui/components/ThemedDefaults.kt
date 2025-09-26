package com.sixflags.android.core.ui.components

import androidx.compose.material.ButtonColors
import androidx.compose.material.ButtonDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import com.sixflags.android.core.ui.components.SixflagsButton.Alternative
import com.sixflags.android.core.ui.components.SixflagsButton.Outlined
import com.sixflags.android.core.ui.components.SixflagsButton.Primary
import com.sixflags.android.core.ui.components.SixflagsButton.Secondary
import com.sixflags.android.core.ui.components.SixflagsButton.Tertiary
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_70
import com.sixflags.android.core.ui.theme.ColorButtonSecondary
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.TertiaryDarkest

@Composable
fun ButtonDefaults.themedDefaults(style: SixflagsButton): ButtonColors {
    return when (style) {
        Primary -> buttonColors(
            backgroundColor = ColorPrimary,
            contentColor = Color.White,
            disabledBackgroundColor = ColorPrimary.copy(alpha = ALPHA_70),
            disabledContentColor = Color.White.copy(alpha = ALPHA_70),
        )
        Secondary -> buttonColors(
            backgroundColor = ColorButtonSecondary,
            contentColor = ColorPrimary,
            disabledBackgroundColor = ColorButtonSecondary.copy(alpha = ALPHA_70),
            disabledContentColor = ColorPrimary.copy(alpha = ALPHA_70),
        )
        Tertiary -> buttonColors(
            backgroundColor = TertiaryDarkest,
            contentColor = Color.White,
            disabledBackgroundColor = ColorPrimary.copy(alpha = ALPHA_70),
            disabledContentColor = Color.White.copy(alpha = ALPHA_70),
        )
        Alternative -> buttonColors(
            backgroundColor = Color.White,
            contentColor = ColorPrimary,
            disabledBackgroundColor = Color.White.copy(alpha = ALPHA_70),
            disabledContentColor = ColorPrimary.copy(alpha = ALPHA_70),
        )
        Outlined -> buttonColors(
            backgroundColor = Color.Transparent,
            contentColor = Color.White,
            disabledBackgroundColor = Color.Transparent,
            disabledContentColor = Color.White.copy(alpha = ALPHA_70),
        )
    }
}
