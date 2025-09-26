package com.sixflags.android.core.ui.components.contentlist

import androidx.annotation.DrawableRes
import androidx.compose.foundation.layout.Arrangement.SpaceEvenly
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.Icon
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.LayoutDirection.Ltr
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.AccessibilityIconContainer
import com.sixflags.android.core.ui.theme.Dimens.PaddingDefault
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.kmp.utils.UiTags.Accessibility.ACCESSIBILITY_CARD
import com.sixflags.kmp.utils.UiTags.Accessibility.VIEW_ACCESSIBILITY_GUIDE

@Composable
fun AccessibilityWidget(
    onClick: () -> Unit,
) {
    ContentWidget(
        modifier = Modifier.tag(ACCESSIBILITY_CARD),
        roundedTopCorners = false,
        roundedBottomCorners = false,
    ) { contentPadding ->
        RoundedBox(
            modifier = Modifier.padding(horizontal = contentPadding.calculateLeftPadding(Ltr)),
            backgroundColor = TertiaryLight,
        ) {
            Column {
                SixflagsText.H5(text = stringResource(id = R.string.AwayFromPark_AccessibilityContent_Title))
                SixflagsText.Body(text = stringResource(id = R.string.AwayFromPark_AccessibilityContent_Caption))
                VerticalSpacer(size = PaddingDefault)
                IconRow()
                VerticalSpacer(size = PaddingDefault)
                SixflagsButton.Primary(
                    modifier = Modifier
                        .fillMaxWidth()
                        .tag(VIEW_ACCESSIBILITY_GUIDE),
                    text = stringResource(id = R.string.AwayFromPark_Accessibility_Action),
                    onClick = onClick,
                )
            }
        }
    }
}

@Composable
private fun IconRow() {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = SpaceEvenly,
    ) {
        IconBox(
            drawableRes = R.drawable.ic_text_size,
            offsetTop = true,
        )
        IconBox(drawableRes = R.drawable.ic_accessible)
        IconBox(
            drawableRes = R.drawable.ic_eye_slash,
            offsetTop = true,
        )
        IconBox(drawableRes = R.drawable.ic_ear)
    }
}

@Composable
private fun IconBox(
    @DrawableRes drawableRes: Int,
    offsetTop: Boolean = false,
) {
    Column {
        if (offsetTop) {
            VerticalSpacer(size = PaddingDefault)
        }
        RoundedBox(
            modifier = Modifier.size(AccessibilityIconContainer),
            backgroundColor = Color.White,
            paddingValues = PaddingValues(SpacingNormal),
        ) {
            Icon(
                modifier = Modifier.size(AccessibilityIconContainer),
                painter = painterResource(id = drawableRes),
                contentDescription = null,
                tint = Color.Black,
            )
        }
    }
}

@Preview
@Composable
private fun AccessibilityWidget_Preview() {
    AccessibilityWidget(onClick = {})
}
