package com.sixflags.android.passes.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.CenterHorizontally
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.AddPassSuccessSize
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.passes.R
import com.sixflags.kmp.utils.UiTags.UploadPass.PASS_STATUS_MESSAGE

@Composable
fun AddPassSuccessWidget(
    successTitle: String,
    successSubtitle: String,
    onAddClicked: () -> Unit,
    onContinueToParkClicked: () -> Unit,
) {
    Column {
        Column(
            modifier = Modifier
                .weight(ONE)
                .fillMaxWidth(),
            horizontalAlignment = CenterHorizontally,
        ) {
            Image(
                modifier = Modifier.size(AddPassSuccessSize),
                painter = painterResource(id = R.drawable.img_pass_success),
                contentDescription = null,
            )
            VerticalSpacer(size = SpacingXXXLarge)
            SixflagsText.H4(
                modifier = Modifier.tag(PASS_STATUS_MESSAGE),
                text = successTitle,
                textColor = ColorPrimary,
                textAlign = TextAlign.Center,
            )
            VerticalSpacer(size = SpacingXXXXSmall)
            SixflagsText.Body(
                text = successSubtitle,
                textColor = ColorPrimary,
            )
        }
        SixflagsButton.Secondary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.ScanPass_Action_AddPass),
            onClick = onAddClicked,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.ScanPass_Action_Continue),
            onClick = onContinueToParkClicked,
        )
        VerticalSpacer(size = SpacingXXLarge)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun AddPassSuccessWidget_Preview() {
    AddPassSuccessWidget(
        successTitle = "2023 Gold Pass",
        successSubtitle = "Has been added successfully",
        onAddClicked = {},
        onContinueToParkClicked = {},
    )
}
