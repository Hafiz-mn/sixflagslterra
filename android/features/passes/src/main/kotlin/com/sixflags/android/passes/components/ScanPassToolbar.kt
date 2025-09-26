package com.sixflags.android.passes.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.extensions.StatusBarHeight
import com.sixflags.android.core.ui.theme.Dimens
import com.sixflags.android.passes.R

@Composable
fun ScanPassToolbar(
    modifier: Modifier = Modifier,
    navigateBack: () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(
                top = Dimens.SpacingXXXSmall + StatusBarHeight,
                start = Dimens.SpacingLarge,
                end = Dimens.SpacingLarge,
            ),
    ) {
        Row {
            HorizontalSpacer(weight = UiConstants.ONE)
            RoundedIconButton(
                iconRes = R.drawable.ic_close,
                onClick = navigateBack,
                iconTint = Color.White,
                backgroundColor = Color.White.copy(alpha = UiConstants.ALPHA_10),
            )
        }
        VerticalSpacer(size = Dimens.SpacingXXLarge)
        SixflagsText.Body(
            text = stringResource(id = R.string.ScanPass_NavHeader_Caption),
            textColor = Color.White.copy(alpha = UiConstants.ALPHA_70),
        )
        SixflagsText.H4(
            text = stringResource(id = R.string.ScanPass_NavHeader_Title),
            textColor = Color.White,
        )
    }
}

@Preview
@Composable
private fun ScanPassToolbar_Preview() {
    ScanPassToolbar(navigateBack = {})
}
