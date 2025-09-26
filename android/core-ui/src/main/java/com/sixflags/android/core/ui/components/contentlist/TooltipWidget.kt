package com.sixflags.android.core.ui.components.contentlist

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterVertically
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextDecoration.Companion.Underline
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.theme.Dimens.SpacingMedium
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.ErrorBackground
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.core.ui.theme.PrimaryRed
import com.sixflags.android.core.ui.theme.TertiaryLight

@Composable
fun TooltipWidget(
    modifier: Modifier = Modifier,
    backgroundColor: Color = TertiaryLight,
    onClick: (() -> Unit)? = null,
    content: @Composable RowScope.() -> Unit,
) {
    RoundedBox(
        modifier = modifier,
        onClick = onClick,
        backgroundColor = backgroundColor,
        paddingValues = PaddingValues(SpacingMedium),
    ) {
        Row(
            verticalAlignment = CenterVertically,
        ) {
            content()
        }
    }
}

@Composable
fun ErrorTooltip(
    modifier: Modifier = Modifier,
    text: String,
    onRetry: (() -> Unit)?,
) {
    TooltipWidget(
        modifier = modifier,
        backgroundColor = ErrorBackground,
    ) {
        Icon(
            painter = painterResource(id = R.drawable.ic_alert),
            contentDescription = null,
            tint = PrimaryRed,
        )
        HorizontalSpacer(size = SpacingXXXSmall)
        SixflagsText.Button(
            modifier = Modifier.weight(1F),
            text = text,
            textColor = PrimaryRed,
        )
        if (onRetry != null) {
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.Button(
                modifier = Modifier
                    .clickable(onClick = onRetry)
                    .padding(SpacingXXXSmall),
                text = stringResource(id = R.string.General_Action_Retry),
                textColor = PrimaryRed,
                textDecoration = Underline,
            )
        }
    }
}

@Preview
@Composable
private fun TooltipWidget_Preview() {
    Column {
        TooltipWidget(onClick = {}) {
            Icon(
                painter = painterResource(id = R.drawable.ic_location),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
            HorizontalSpacer(size = SpacingXXXSmall)
            SixflagsText.Button(
                modifier = Modifier.weight(1F),
                text = "Enable location service in Settings to get directions and check-ins",
            )
            Icon(
                modifier = Modifier
                    .padding(SpacingXXXSmall),
                painter = painterResource(id = R.drawable.ic_close),
                contentDescription = null,
                tint = PrimaryNavyBlue,
            )
        }

        ErrorTooltip(text = "Couldn't load data") {
        }
    }
}
