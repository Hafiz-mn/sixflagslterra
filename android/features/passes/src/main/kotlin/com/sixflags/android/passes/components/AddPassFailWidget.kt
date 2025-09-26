package com.sixflags.android.passes.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement.Center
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
import com.sixflags.android.core.ui.core.UiConstants
import com.sixflags.android.core.ui.theme.ColorPrimary
import com.sixflags.android.core.ui.theme.Dimens.AddPassFailSize
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXSmall
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.passes.R

@Composable
fun AddPassFailWidget(
    modifier: Modifier = Modifier,
    title: String,
    caption: String,
    onPurchasePassClicked: () -> Unit,
    onTryAgainClicked: () -> Unit,
) {
    Column(modifier) {
        AddPassErrorWidget(
            modifier = Modifier
                .weight(UiConstants.ONE)
                .fillMaxWidth(),
            title = title,
            caption = caption,
        )
        SixflagsButton.Secondary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.ScanPass_Action_PurchasePass),
            onClick = onPurchasePassClicked,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.ScanPass_Action_TryAgain),
            onClick = onTryAgainClicked,
        )
        VerticalSpacer(size = SpacingXXLarge)
    }
}

@Composable
fun AddPassErrorWidget(
    modifier: Modifier = Modifier,
    title: String,
    caption: String,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = CenterHorizontally,
        verticalArrangement = Center,
    ) {
        Image(
            modifier = Modifier.size(AddPassFailSize),
            painter = painterResource(id = R.drawable.img_pass_fail),
            contentDescription = null,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsText.H5(
            text = title,
            textColor = ColorPrimary,
        )
        VerticalSpacer(size = SpacingXXXXSmall)
        SixflagsText.Body(
            text = caption,
            textColor = Tertiary,
            textAlign = TextAlign.Center,
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFFFF)
@Composable
private fun AddPassFailWidget_Preview() {
    AddPassFailWidget(
        title = "Something has went wrong",
        caption = "We are unable to locate your Pass record. Please check your name and Pass number.",
        onTryAgainClicked = {},
        onPurchasePassClicked = {},
    )
}
