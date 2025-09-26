package com.sixflags.android.core.ui.components.text

import androidx.compose.foundation.BorderStroke
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.Transparent
import androidx.compose.ui.graphics.Color.Companion.White
import com.sixflags.android.core.ui.components.text.SixflagsTextInput.Primary
import com.sixflags.android.core.ui.components.text.SixflagsTextInput.Secondary
import com.sixflags.android.core.ui.components.text.TextCornerRadius.FULLY_ROUNDED
import com.sixflags.android.core.ui.components.text.TextCornerRadius.HALF_ROUNDED
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_20
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.OneDp
import com.sixflags.android.core.ui.theme.PaleGray
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.core.ui.theme.TertiaryDarkest
import com.sixflags.android.core.ui.theme.TextInputBorder

data class TextInputProps(
    val backgroundColor: Color,
    val borderStroke: BorderStroke,
    val textColor: Color,
    val hintColor: Color,
    val cornerRadius: TextCornerRadius,
    val errorColor: Color,
)

@Composable
fun SixflagsTextInput.getTextInputProps(
    hasFocus: Boolean,
    isError: Boolean,
): TextInputProps {
    return when (this) {
        Primary -> {
            TextInputProps(
                borderStroke = BorderStroke(
                    width = OneDp,
                    color = if (isError) TertiaryDarkest else ColorPrimary.copy(alpha = ALPHA_20),
                ),
                backgroundColor = White,
                textColor = ColorPrimary,
                hintColor = Tertiary,
                cornerRadius = HALF_ROUNDED,
                errorColor = TertiaryDarkest,
            )
        }
        Secondary -> {
            TextInputProps(
                borderStroke = BorderStroke(
                    width = OneDp,
                    color = if (hasFocus) TextInputBorder else Transparent,
                ),
                backgroundColor = PaleGray,
                textColor = ColorPrimary,
                hintColor = Tertiary,
                cornerRadius = FULLY_ROUNDED,
                errorColor = TertiaryDarkest,
            )
        }
    }
}
