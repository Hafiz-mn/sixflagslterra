package com.sixflags.android.gaming.components

import androidx.compose.animation.animateContentSize
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusDirection.Companion.Down
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction.Companion.Next
import androidx.compose.ui.tooling.preview.Preview
import com.sixflags.android.core.ui.components.VerticalSpacer
import com.sixflags.android.core.ui.components.text.SixflagsText
import com.sixflags.android.core.ui.components.text.SixflagsTextInput
import com.sixflags.android.core.ui.extensions.asKeyboardCapitalization
import com.sixflags.android.core.ui.extensions.asKeyboardType
import com.sixflags.android.core.ui.theme.Dimens.SpacingLarge
import com.sixflags.android.core.ui.theme.Dimens.SpacingNormal
import com.sixflags.android.core.ui.theme.Dimens.SpacingXXXSmall
import com.sixflags.android.core.ui.theme.Dimens.TextSizeSmall
import com.sixflags.kmp.core.ui.model.FormInput
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupContent.PlayerDetailsComponent
import com.sixflags.kmp.gaming.presentation.signup.model.GamingSignupInputId

@Composable
fun PlayerDetailsWidget(
    modifier: Modifier = Modifier,
    uiModel: PlayerDetailsComponent,
    onFieldChange: (GamingSignupInputId, String) -> Unit,
) {
    val softKeyboard = LocalSoftwareKeyboardController.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    Column(
        modifier =
        modifier
            .fillMaxWidth()
            .background(White)
            .padding(top = SpacingLarge, start = SpacingLarge, end = SpacingLarge)
            .animateContentSize(),
    ) {
        SixflagsText.S5(
            text = uiModel.title,
        )
        VerticalSpacer(size = SpacingNormal)
        uiModel.detailsForm.forEachIndexed { index, formInputUiModel ->
            FormInputField(
                modifier =
                if (index == 0) {
                    Modifier
                        .focusRequester(focusRequester)
                        .animateContentSize()
                } else {
                    Modifier.animateContentSize()
                },
                uiModel = formInputUiModel,
                onTextChange = { newValue ->
                    when (formInputUiModel.id) {
                        GamingSignupInputId.AGE ->
                            if (newValue.length <= MAX_AGE_LENGTH) {
                                onFieldChange(formInputUiModel.id, newValue)
                            }
                        else -> onFieldChange(formInputUiModel.id, newValue)
                    }
                },
                onImeAction = {
                    if (index != uiModel.detailsForm.lastIndex) {
                        focusManager.moveFocus(Down)
                    } else {
                        focusManager.clearFocus()
                        softKeyboard?.hide()
                    }
                },
            )
            VerticalSpacer(size = SpacingNormal)
        }
    }
}

@Composable
private fun FormInputField(
    modifier: Modifier = Modifier,
    uiModel: FormInput<GamingSignupInputId>,
    onTextChange: (String) -> Unit,
    onImeAction: KeyboardActionScope.() -> Unit,
) {
    Column {
        SixflagsText.Body(
            text = uiModel.label,
            textSize = TextSizeSmall,
        )
        VerticalSpacer(size = SpacingXXXSmall)
        SixflagsTextInput.Primary(
            modifier = modifier.fillMaxWidth(),
            text = uiModel.value,
            onTextChange = onTextChange,
            imeAction = Next,
            keyboardType = uiModel.inputType.asKeyboardType(),
            errorMessage = uiModel.error,
            capitalization = uiModel.inputType.asKeyboardCapitalization(),
            onImeAction = onImeAction,
        )
    }
}

private const val MAX_AGE_LENGTH = 2

@Preview
@Composable
private fun PlayerDetailsWidget_Preview() {
    val uiModel =
        PlayerDetailsComponent(
            title = "Your Details",
            detailsForm =
            listOf(
                FormInput(
                    id = GamingSignupInputId.FIRST_NAME,
                    label = "First Name",
                ),
                FormInput(
                    id = GamingSignupInputId.LAST_NAME,
                    label = "Last Name",
                ),
                FormInput(
                    id = GamingSignupInputId.AGE,
                    label = "Age",
                ),
            ),
        )
    PlayerDetailsWidget(uiModel = uiModel, onFieldChange = { _, _ -> })
}
