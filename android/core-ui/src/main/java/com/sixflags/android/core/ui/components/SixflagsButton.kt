package com.sixflags.android.core.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.Button
import androidx.compose.material.ButtonDefaults
import androidx.compose.material.CircularProgressIndicator
import androidx.compose.material.Icon
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_50
import com.sixflags.android.core.ui.core.UiConstants.PERCENT_HALF
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.ButtonHeight
import com.sixflags.android.core.ui.theme.Dimens.PaddingHalf
import com.sixflags.android.core.ui.theme.Dimens.ProgressIndicatorButton
import com.sixflags.android.core.ui.theme.Dimens.TwoDp
import com.sixflags.android.core.ui.theme.SixFlagsTheme

/**
 * Core Button UI components across the six flags application. Renders the correct button style
 * based on the enum type declared.
 *
 * Can be used like the following:
 * ```
 * SixflagsButton.Primary(
 *     text = "Hello, World!",
 *     onClick = ::performSomeAction,
 * )
 * ```
 */
enum class SixflagsButton {
    Primary,
    Secondary,
    Tertiary,
    Alternative,
    Outlined,
    ;

    /**
     * @param onClick - Is not invoked when [isLoading] is true to prevent clicking on loading buttons
     */
    @Composable
    operator fun invoke(
        modifier: Modifier = Modifier,
        text: String,
        maxLines: Int = Int.MAX_VALUE,
        overflow: TextOverflow = TextOverflow.Clip,
        isEnabled: Boolean = true,
        isLoading: Boolean = false,
        contentPadding: PaddingValues = ButtonDefaults.ContentPadding,
        @DrawableRes leadingIcon: Int? = null,
        @DrawableRes followingIcon: Int? = null,
        onClick: () -> Unit,
    ) {
        val foregroundColor = when (this) {
            Primary -> Color.White
            Secondary -> ColorPrimary
            Tertiary -> Color.White
            Alternative -> ColorPrimary
            Outlined -> Color.White
        }
        val border = when (this) {
            Outlined -> BorderStroke(TwoDp, Color.White)
            else -> null
        }

        Button(
            modifier = Modifier
                .height(ButtonHeight)
                .then(modifier),
            shape = RoundedCornerShape(percent = PERCENT_HALF),
            border = border,
            colors = ButtonDefaults.themedDefaults(style = this),
            onClick = { if (!isLoading) onClick() },
            enabled = isEnabled,
            contentPadding = contentPadding,
            content = {
                AnimatedVisibility(visible = !isLoading) {
                    Row {
                        if (leadingIcon != null) {
                            Icon(
                                painter = painterResource(id = leadingIcon),
                                contentDescription = null,
                                tint = if (isEnabled) foregroundColor else foregroundColor.copy(alpha = PERCENT_50),
                            )
                            HorizontalSpacer(size = PaddingHalf)
                        }
                        Text(
                            style = SixFlagsTheme.typography.button,
                            text = text,
                            maxLines = maxLines,
                            overflow = overflow,
                            color = if (isEnabled) foregroundColor else foregroundColor.copy(alpha = PERCENT_50),
                        )
                        if (followingIcon != null) {
                            HorizontalSpacer(size = PaddingHalf)
                            Icon(
                                painter = painterResource(id = followingIcon),
                                contentDescription = null,
                                tint = if (isEnabled) foregroundColor else foregroundColor.copy(alpha = PERCENT_50),
                            )
                        }
                    }
                }
                AnimatedVisibility(visible = isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(ProgressIndicatorButton),
                        color = foregroundColor,
                    )
                }
            },
        )
    }
}

@Preview
@Composable
private fun SixflagsButton_Primary_Preview() {
    Column {
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = false,
            onClick = {},
        )
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = true,
            onClick = {},
        )
    }
}

@Preview
@Composable
private fun SixflagsButton_Secondary_Preview() {
    Column {
        SixflagsButton.Secondary(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = false,
            onClick = {},
        )
        SixflagsButton.Secondary(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = true,
            onClick = {},
        )
    }
}

@Preview
@Composable
private fun SixflagsButton_Alternative_Preview() {
    Column {
        SixflagsButton.Alternative(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = false,
            onClick = {},
        )
        SixflagsButton.Alternative(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = true,
            onClick = {},
        )
    }
}

@Preview
@Composable
private fun SixflagsButton_Outlined_Preview() {
    Column {
        SixflagsButton.Outlined(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = false,
            onClick = {},
        )
        SixflagsButton.Outlined(
            modifier = Modifier.fillMaxWidth(),
            text = BUTTON_TEXT,
            isEnabled = true,
            isLoading = true,
            onClick = {},
        )
    }
}

private const val BUTTON_TEXT = "Hello World"
