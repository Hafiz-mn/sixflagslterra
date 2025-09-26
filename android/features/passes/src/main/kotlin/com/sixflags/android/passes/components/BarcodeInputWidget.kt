package com.sixflags.android.passes.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment.Companion.Center
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color.Companion.Black
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType.Companion.Text
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.RoundedBox
import com.sixflags.android.core.ui.components.RoundedIconButton
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.text.SixflagsTextInput
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_50
import com.sixflags.android.core.ui.core.UiConstants.ALPHA_90
import com.sixflags.android.core.ui.extensions.tag
import com.sixflags.android.core.ui.theme.Dimens.SCAN_AREA_ASPECT_RATIO
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingXSmall
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.PrimaryNavyBlue
import com.sixflags.android.passes.R
import com.sixflags.kmp.utils.UiTags.UploadPass.PROCEED_BUTTON

@Composable
fun BarcodeInputWidget(
    modifier: Modifier = Modifier,
    text: String,
    onTextChange: (String) -> Unit,
    isCtaEnabled: Boolean,
    focusRequester: FocusRequester,
    onSubmit: () -> Unit,
) {
    val iconBgColor by animateColorAsState(
        targetValue = if (isCtaEnabled) PrimaryNavyBlue else PrimaryNavyBlue.copy(alpha = ALPHA_50),
    )
    RoundedBox(
        modifier = modifier
            .padding(horizontal = SpacingLarge)
            .fillMaxWidth()
            .aspectRatio(SCAN_AREA_ASPECT_RATIO),
        backgroundColor = Black.copy(alpha = ALPHA_90),
        contentAlignment = Center,
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .align(Center),
        ) {
            SixflagsText.Body(
                text = stringResource(id = R.string.ScanPass_Input_PassNumberHint),
                textColor = White,
            )
            VerticalSpacer(size = SpacingXXXSmall)
            SixflagsTextInput.Primary(
                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                text = text,
                onTextChange = onTextChange,
                keyboardType = Text,
                imeAction = ImeAction.Go,
                onImeAction = { onSubmit() },
                trailingIcon = {
                    RoundedIconButton(
                        modifier = Modifier.padding(end = SpacingXSmall).tag(PROCEED_BUTTON),
                        iconRes = R.drawable.ic_arrow_forward,
                        backgroundColor = iconBgColor,
                        onClick = { if (isCtaEnabled) onSubmit() },
                    )
                },
                transformation = VisualTransformation { annotatedText ->
                    TransformedText(
                        AnnotatedString(annotatedText.chunked(INPUT_CHUNK_SIZE).joinToString(" ")),
                        object : OffsetMapping {
                            override fun originalToTransformed(offset: Int): Int {
                                val additionalSpace = ((offset - 1) / INPUT_CHUNK_SIZE)
                                return if (offset == 0) offset else offset + additionalSpace
                            }

                            override fun transformedToOriginal(offset: Int): Int {
                                val additionalSpace = ((offset - 1) / INPUT_CHUNK_SIZE)
                                return if (offset == 0) offset else offset - additionalSpace
                            }
                        },
                    )
                },
            )
        }
    }
}

private const val INPUT_CHUNK_SIZE = 3

@Preview
@Composable
private fun BarcodeInputWidget_Preview() {
    val focusRequester = FocusRequester()
    BarcodeInputWidget(
        text = "1234567",
        onTextChange = {},
        onSubmit = {},
        focusRequester = focusRequester,
        isCtaEnabled = false,
    )
}
