package com.sixflags.android.core.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Alignment.Companion.End
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.window.Dialog
import com.sixflags.android.core.ui.R
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.RadiusLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.TertiaryLight
import com.sixflags.kmp.utils.UiTags.Common.CLOSE_BUTTON

@Composable
fun AlertDialog(
    title: @Composable () -> Unit,
    message: @Composable (() -> Unit)? = null,
    primaryAction: @Composable () -> Unit,
    secondaryAction: @Composable () -> Unit = {},
    onDismissed: () -> Unit = {},
    showCloseIcon: Boolean = true,
) {
    Dialog(onDismissRequest = onDismissed) {
        Column(
            Modifier
                .clip(RoundedCornerShape(RadiusLarge))
                .background(color = White)
                .fillMaxWidth()
                .padding(SpacingNormal),
            horizontalAlignment = CenterHorizontally,
        ) {
            if (showCloseIcon) {
                RoundedIconButton(
                    modifier = Modifier
                        .tag(CLOSE_BUTTON)
                        .align(End),
                    backgroundColor = TertiaryLight,
                    iconRes = R.drawable.ic_close,
                    iconTint = ColorPrimary,
                    onClick = onDismissed,
                )
            }
            title()
            VerticalSpacer(SpacingXXXSmall)
            if (message != null) {
                message()
                VerticalSpacer(SpacingNormal)
            }
            primaryAction()
            VerticalSpacer(SpacingNormal)
            secondaryAction()
        }
    }
}
