package com.sixflags.android.passes.components

import android.util.Size
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment.Companion.BottomCenter
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.SixflagsButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.text.SixflagsTextInput
import com.sixflags.android.core.ui.core.UiConstants.ONE
import com.sixflags.android.core.ui.extensions.NavigationBarHeight
import com.sixflags.android.core.ui.extensions.heightFromBottomOfScreen
import com.sixflags.android.core.ui.theme.ColorText
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXXLarge
import com.sixflags.android.core.ui.theme.Tertiary
import com.sixflags.android.passes.R
import com.sixflags.android.passes.model.ScanArea

@Composable
fun BoxScope.ScanPassBottomModel(
    modifier: Modifier = Modifier,
    scanArea: ScanArea,
    content: @Composable ColumnScope.() -> Unit,
) {
    val height = heightFromBottomOfScreen(topOffset = scanArea.offset.y)
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .height(height)
            .clip(RoundedCornerShape(topStart = SpacingLarge, topEnd = SpacingLarge))
            .background(White)
            .padding(start = SpacingLarge, end = SpacingLarge, bottom = NavigationBarHeight)
            .align(BottomCenter),
    ) {
        VerticalSpacer(size = SpacingXXXXLarge)
        content()
        VerticalSpacer(size = SpacingXXLarge)
    }
}

@Composable
fun NameInputModalContent(
    nameText: String,
    onNameTextChange: (String) -> Unit,
    onConfirmPassClick: () -> Unit,
    isLoading: Boolean,
    onLookupClicked: () -> Unit,
) {
    val softKeyboard = LocalSoftwareKeyboardController.current
    Column {
        SixflagsText.Body(
            text = stringResource(id = R.string.ScanPass_Content_ConfirmNameText),
            textColor = Tertiary,
        )
        VerticalSpacer(size = SpacingXXLarge)
        SixflagsText.BodySemiBold(
            text = stringResource(id = R.string.ScanPass_Input_LastNameHint),
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsTextInput.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = nameText,
            onTextChange = onNameTextChange,
            onImeAction = {
                softKeyboard?.hide()
                onConfirmPassClick()
            },
            imeAction = ImeAction.Done,
        )
        VerticalSpacer(weight = ONE)
        SixflagsButton.Primary(
            modifier = Modifier.fillMaxWidth(),
            text = stringResource(id = R.string.ScanPass_Action_ConfirmPass),
            onClick = onConfirmPassClick,
            isLoading = isLoading,
        )
        VerticalSpacer(size = SpacingXXLarge)
        HelpTextRow(
            text = stringResource(id = R.string.ScanPass_Content_CantFindInformation),
            textColor = ColorText,
            buttonText = stringResource(id = R.string.ScanPass_Content_LookupPass),
            onTextClick = onLookupClicked,
        )
    }
}

@Preview
@Composable
private fun ScanPassBottomModal_Preview() {
    val scanArea =
        ScanArea(
            offset = Offset.Zero,
            size = Size(0, 0),
        )
    Box {
        ScanPassBottomModel(
            scanArea = scanArea,
            content = {
                NameInputModalContent(
                    nameText = "Greenleaf",
                    onNameTextChange = {},
                    onConfirmPassClick = {},
                    isLoading = false,
                    onLookupClicked = {},
                )
            },
        )
    }
}

@Preview
@Composable
private fun ScanPassBottomModalSuccess_Preview() {
    val scanArea =
        ScanArea(
            offset = Offset.Zero,
            size = Size(0, 0),
        )
    Box {
        ScanPassBottomModel(
            scanArea = scanArea,
            content = {
                AddPassSuccessWidget(
                    successTitle = "Gold Pass",
                    successSubtitle = "Has been added successfully",
                    onAddClicked = {},
                    onContinueToParkClicked = {},
                )
            },
        )
    }
}
