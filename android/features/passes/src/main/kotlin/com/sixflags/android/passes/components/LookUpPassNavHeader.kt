package com.sixflags.android.passes.components

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.material.Icon
import androidx.compose.material.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import com.sixflags.android.core.ui.components.HorizontalSpacer
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_70
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.passes.R
import com.sixflags.kmp.utils.UiTags.Common.CLOSE_BUTTON

@Composable
fun LookUpPassNavHeader(
    modifier: Modifier = Modifier,
    exitPassLookup: () -> Unit,
) {
    Column(modifier = modifier) {
        Row {
            HorizontalSpacer(weight = ONE)
            IconButton(onClick = exitPassLookup) {
                Icon(
                    painterResource(id = R.drawable.ic_close),
                    contentDescription = stringResource(id = R.string.General_Close_ContentDesc),
                    modifier = Modifier.tag(CLOSE_BUTTON),
                    tint = PrimaryNavyBlue,
                )
            }
        }
        VerticalSpacer(size = SpacingXXLarge)
        SixflagsText.Body(
            text = stringResource(id = R.string.LookUpPass_NavHeader_Caption),
            textColor = PrimaryNavyBlue.copy(alpha = ALPHA_70),
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.H4(
            text = stringResource(id = R.string.LookUpPass_NavHeader_Title),
            textColor = PrimaryNavyBlue,
        )
    }
}
